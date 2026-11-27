
# Q2 - API Security Testing Using HMAC-SHA256

## Objective
To develop and test a local mock transaction API with HMAC-SHA256 authentication, timestamp validation, and replay attack protection.

## Technologies Used
- Java 17
- RestAssured
- JUnit 5
- Maven
- Node.js
- Express.js
- JavaScript
- HMAC-SHA256

## Project Structure
- java-api-automation/api-automation/
  - src/main/java/ - Java application source.
  - src/test/java/ - API security and JUnit test cases.
  - pom.xml - Maven dependencies.
- mock-api/
  - server.js - Local Express mock API.

## API Implementation

### 1. Create Transaction
- Sends a POST request to `/api/transactions`.
- Creates a unique transaction entity ID.
- Returns the generated entity ID.

### 2. Update Transaction
- Sends a PUT request to `/api/transactions/{entityId}`.
- Requires `X-Signature-Auth` and `X-Timestamp` headers.
- Validates the HMAC-SHA256 signature.

### 3. HMAC-SHA256 Authentication
The signature is generated using:

`HMAC-SHA256(SECRET_KEY, rawBody + "|" + entityId + "|" + timestamp)`

The server preserves the raw JSON body to validate the exact request content.

### 4. Timestamp Validation
- Uses a live Unix timestamp in seconds.
- Rejects invalid or expired timestamps.
- Allows a maximum timestamp difference of 30 seconds.

### 5. Replay Attack Protection
- Rejects modified request bodies signed with the original signature.
- Allows each valid signature to be used only once.
- Uses constant-time signature comparison.

## Java Automation Tests

### HmacSecurityTest.java
1. Creates a transaction using POST.
2. Captures the generated entity ID.
3. Generates an HMAC-SHA256 signature.
4. Sends an authenticated PUT request.
5. Replays the request with a modified body and original signature.
6. Verifies that the modified replay is rejected.
7. Sends the exact original request again.
8. Verifies duplicate signature rejection.
9. Checks that the modified replay is dispatched within 300 ms of the original PUT completion.

### AppTest.java
A basic JUnit 5 test to verify that the testing framework executes successfully.

## Execution Instructions

### Start Mock API
```bash
cd mock-api
npm install
node server.js
```

### Run Java Tests
Open another terminal:
```bash
cd java-api-automation/api-automation
mvn test
```

## Verified Execution Results

| Test | Result |
|---|---|
| Transaction creation | HTTP 201 |
| Original signed PUT | HTTP 200 |
| Modified-body replay | HTTP 401 |
| Exact duplicate replay | HTTP 401 |
| Replay dispatch gap | 0 ms |
| Modified replay response time | 20 ms |

## Conclusion
The project demonstrates API authentication using HMAC-SHA256, raw request-body verification, timestamp validation, and replay attack prevention through Java RestAssured tests and a local Node.js mock API.
