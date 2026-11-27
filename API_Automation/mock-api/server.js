
const express = require("express");
const crypto = require("crypto");

const app = express();
const PORT = 4000;

// Demo secret: local assignment testing only
const SECRET_KEY = "FrugalTesting-Demo-Secret-2026";

// Preserve the exact incoming JSON text
app.use(express.text({ type: "application/json" }));

const transactions = new Map();
const usedSignatures = new Set();

function generateSignature(rawBody, entityId, timestamp) {
    const message = `${rawBody}|${entityId}|${timestamp}`;

    return crypto
        .createHmac("sha256", SECRET_KEY)
        .update(message, "utf8")
        .digest("hex");
}

// Health check
app.get("/health", (req, res) => {
    res.json({ status: "UP" });
});

// Create transaction
app.post("/api/transactions", (req, res) => {
    try {
        const data = JSON.parse(req.body);

        const entityId = "TXN-" + crypto.randomUUID();

        transactions.set(entityId, {
            entityId,
            amount: data.amount,
            status: "CREATED"
        });

        res.status(201).json({
            message: "Transaction created",
            entityId,
            amount: data.amount
        });

    } catch (error) {
        res.status(400).json({
            error: "Invalid JSON"
        });
    }
});

// Update transaction with HMAC authentication
app.put("/api/transactions/:entityId", (req, res) => {
    const entityId = req.params.entityId;

    const signature = req.get("X-Signature-Auth");
    const timestamp = req.get("X-Timestamp");

    if (!transactions.has(entityId)) {
        return res.status(404).json({
            error: "Transaction not found"
        });
    }

    if (!signature || !timestamp || !req.body) {
        return res.status(401).json({
            error: "Missing authentication headers or body"
        });
    }

    // Reject stale timestamps
    const requestTime = Number(timestamp);
    const currentTime = Math.floor(Date.now() / 1000);

    if (
        !Number.isSafeInteger(requestTime) ||
        Math.abs(currentTime - requestTime) > 30
    ) {
        return res.status(401).json({
            error: "Expired or invalid timestamp"
        });
    }

    const expectedSignature =
        generateSignature(req.body, entityId, timestamp);

    // Constant-time signature comparison
    const received = Buffer.from(signature, "hex");
    const expected = Buffer.from(expectedSignature, "hex");

    if (
        received.length !== expected.length ||
        !crypto.timingSafeEqual(received, expected)
    ) {
        return res.status(401).json({
            error: "Invalid HMAC signature"
        });
    }

    // Each valid signature can be used only once
    if (usedSignatures.has(signature)) {
        return res.status(401).json({
            error: "Replay request rejected"
        });
    }

    usedSignatures.add(signature);

    try {
        const data = JSON.parse(req.body);

        const updated = {
            entityId,
            amount: data.amount,
            status: "UPDATED"
        };

        transactions.set(entityId, updated);

        return res.status(200).json({
            message: "Transaction updated",
            transaction: updated
        });

    } catch (error) {
        return res.status(400).json({
            error: "Invalid JSON payload"
        });
    }
});

app.listen(PORT, () => {
    console.log(`Q2 Mock API running at http://localhost:${PORT}`);
    console.log("HMAC-SHA256 verification enabled");
});

