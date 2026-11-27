
package com.frugaltesting.api;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

public class HmacSecurityTest {

    private static final String BASE_URL = "http://localhost:4000";
    private static final String SECRET = "FrugalTesting-Demo-Secret-2026";

    // Generate HMAC-SHA256 signature
    private String generateHmac(
            String body,
            String entityId,
            String timestamp
    ) throws Exception {

        String message = body + "|" + entityId + "|" + timestamp;

        Mac mac = Mac.getInstance("HmacSHA256");

        SecretKeySpec key = new SecretKeySpec(
                SECRET.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"
        );

        mac.init(key);

        byte[] hash = mac.doFinal(
                message.getBytes(StandardCharsets.UTF_8)
        );

        return HexFormat.of().formatHex(hash);
    }

    @Test
    public void testHmacReplayAttack() throws Exception {

        RestAssured.baseURI = BASE_URL;

        // 1. Create transaction using POST
        String createBody = "{\"amount\":\"100.00\"}";

        Response createResponse =
                given()
                        .contentType("application/json")
                        .body(createBody)
                .when()
                        .post("/api/transactions");

        assertEquals(201, createResponse.statusCode());

        String entityId =
                createResponse.jsonPath().getString("entityId");

        assertNotNull(entityId);

        System.out.println("Created entity: " + entityId);

        // 2. Generate signed PUT request
        String originalBody = "{\"amount\":\"150.00\"}";

        String timestamp =
                String.valueOf(System.currentTimeMillis() / 1000);

        String originalSignature =
                generateHmac(originalBody, entityId, timestamp);

        long firstStarted = System.nanoTime();

        Response firstResponse =
                given()
                        .contentType("application/json")
                        .header("X-Signature-Auth", originalSignature)
                        .header("X-Timestamp", timestamp)
                        .body(originalBody)
                .when()
                        .put("/api/transactions/" + entityId);

        long firstCompletion = System.nanoTime();

        assertEquals(200, firstResponse.statusCode());

        System.out.println("Original signed PUT accepted!");

        // 3. Modified-body replay using original signature
        String modifiedBody = "{\"amount\":\"950.00\"}";

        long replayStarted = System.nanoTime();

        Response replayResponse =
                given()
                        .contentType("application/json")
                        .header("X-Signature-Auth", originalSignature)
                        .header("X-Timestamp", timestamp)
                        .body(modifiedBody)
                .when()
                        .put("/api/transactions/" + entityId);

        long replayCompletion = System.nanoTime();

        long replayGapMs =
                (replayStarted - firstCompletion) / 1_000_000;

        long replayResponseTimeMs =
                (replayCompletion - replayStarted) / 1_000_000;

        System.out.println("Replay sent after: " + replayGapMs + " ms");
        System.out.println(
                "Replay response time: " + replayResponseTimeMs + " ms"
        );

        assertTrue(
                replayGapMs <= 300,
                "Modified replay was not sent within 300 ms"
        );

        System.out.println(
                "Tampered replay response: " + replayResponse.statusCode()
        );

        System.out.println(
                "Replay response body: " + replayResponse.asString()
        );

        assertEquals(
                401,
                replayResponse.statusCode(),
                "Tampered replay should be rejected"
        );

        // 4. Exact duplicate replay using original body and signature
        System.out.println("Testing exact duplicate replay...");

        Response duplicateResponse =
                given()
                        .contentType("application/json")
                        .header("X-Signature-Auth", originalSignature)
                        .header("X-Timestamp", timestamp)
                        .body(originalBody)
                .when()
                        .put("/api/transactions/" + entityId);

        System.out.println(
                "Duplicate replay status: " +
                duplicateResponse.statusCode()
        );

        System.out.println(
                "Duplicate replay response: " +
                duplicateResponse.asString()
        );

        assertEquals(
                401,
                duplicateResponse.statusCode(),
                "Duplicate request must be rejected"
        );

        assertTrue(
                duplicateResponse.asString().contains(
                        "Replay request rejected"
                ),
                "Expected replay rejection message"
        );

        System.out.println(
                "Exact duplicate replay rejected successfully!"
        );

        System.out.println(
                "HMAC replay attack rejected successfully!"
        );
    }
}
