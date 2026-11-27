
const express = require("express");
const http = require("http");
const WebSocket = require("ws");

const app = express();
const server = http.createServer(app);
const wss = new WebSocket.Server({ server });

app.use(express.json());
app.use(express.static("public"));

// Transaction API with payload validation
app.post("/api/transaction", (req, res) => {

    const { amount } = req.body;

    console.log("Transaction request received:", req.body);

    // Accept only valid decimal amount strings
    if (
        typeof amount !== "string" ||
        !/^\d+(\.\d{1,2})?$/.test(amount)
    ) {
        return res.status(400).json({
            status: "ERROR",
            message: "Invalid transaction amount format",
            errorCode: "INVALID_AMOUNT"
        });
    }

    return res.status(200).json({
        status: "SUCCESS",
        message: "Transaction processed successfully",
        amount: amount
    });
});


let packetCount = 0;

wss.on("connection", (socket) => {
    console.log("Dashboard connected");

    const pendingTimers = new Set();

    const sendPacket = () => {
        packetCount++;

        // Capture this packet's ID immediately
        const currentPacketId = packetCount;

        const packet = {
            packetId: currentPacketId,
            value: Math.floor(Math.random() * 1000),
            timestamp: Date.now()
        };

        // Drop every 4th packet
        if (currentPacketId % 4 === 0) {
            console.log("Dropped packet:", currentPacketId);
            return;
        }

        // Random latency between 2000 and 7000 ms
        const jitter = Math.floor(Math.random() * 5001) + 2000;
        const scheduledAt = Date.now();

        console.log(
            `Packet ${currentPacketId} scheduled with ${jitter} ms latency`
        );

        const timer = setTimeout(() => {
            pendingTimers.delete(timer);

            if (socket.readyState === WebSocket.OPEN) {
                const actualDelay = Date.now() - scheduledAt;

                packet.actualDelayMs = actualDelay;

                socket.send(JSON.stringify(packet));

                console.log(
                    `Sent packet ${currentPacketId} | Actual delay: ${actualDelay} ms`
                );
            }
        }, jitter);

        pendingTimers.add(timer);
    };

    const interval = setInterval(sendPacket, 1000);

    socket.on("close", () => {
        clearInterval(interval);

        // Clean up outstanding delayed packets
        for (const timer of pendingTimers) {
            clearTimeout(timer);
        }

        pendingTimers.clear();

        console.log("Dashboard disconnected");
    });
});


app.get("/health", (req, res) => {
    res.json({ status: "UP" });
});

const PORT = 3000;

server.listen(PORT, () => {
    console.log(`Dashboard server running at http://localhost:${PORT}`);
});
