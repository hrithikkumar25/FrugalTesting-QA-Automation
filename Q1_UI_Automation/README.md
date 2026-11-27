
# Q1 - UI Automation Under Unstable Network Conditions

## Objective
To build and test an interactive transaction dashboard under simulated network instability, synchronization delays, interrupted interactions, and malformed transaction payloads.

## Technologies Used
- Java 17
- Playwright
- Maven
- HTML5
- CSS3
- JavaScript
- Node.js
- Express.js
- WebSocket

## Project Structure
- java-automation/ - Java Playwright automation code.
- mock-dashboard/server.js - Node.js server, transaction API and WebSocket simulation.
- mock-dashboard/public/ - HTML, CSS and JavaScript frontend dashboard.
- pom.xml - Maven dependencies and configuration.

## Dashboard Implementation

### HTML
- Created the transaction monitoring dashboard structure.
- Added transaction chart, performance cards, network monitor and validation panel.
- Added accessible labels and status elements for automation.

### CSS
- Designed a responsive dark-themed dashboard.
- Added gradient cards, interactive chart bars and styled transaction panels.
- Added hover and selection effects.

### JavaScript
- Implemented live WebSocket data updates.
- Added interactive transaction selection.
- Implemented valid and invalid transaction testing.
- Displayed transaction success and error messages.
- Updated dashboard statistics using incoming packets.

## Backend Implementation
- Node.js and Express.js local server.
- POST transaction API with amount validation.
- WebSocket server for live dashboard updates.
- Random network jitter between 2 and 7 seconds.
- Drops every fourth server-side packet.
- Cleans up pending timers when a client disconnects.

## Java Automation Features

### 1. Dynamic State Guardian
- Checks dashboard synchronization state.
- Verifies four visible chart bars.
- Uses Playwright waitForFunction with a 15-second timeout.

### 2. Triple-Click and Retry
- Performs triple-click with a 30 ms click delay.
- Demonstrates a simulated temporary interaction failure.
- Uses retry attempts with exponential backoff.
- Maximum attempts: 3.

### 3. Browser-Level WebSocket Interception
- Intercepts incoming WebSocket frames.
- Counts intercepted frames.
- Drops every fourth intercepted frame.
- Forwards the remaining frames.

### 4. Malformed Payload Testing
- Sends malformed payload `0xFF`.
- Verifies the transaction API rejects the payload.
- Checks the displayed validation error message.

### 5. Circuit Breaker Demonstration
- Stops retrying after the maximum configured attempts.
- Reports an error when all retries fail.

## Execution Instructions

### Start the Dashboard Server
```bash
cd mock-dashboard
npm install
node server.js
```

Open:
`http://localhost:3000`

### Run Java Automation
Open another terminal:
```bash
cd java-automation
mvn "-Dexec.mainClass=com.frugaltesting.automation.AutomationTest" compile exec:java
```

## Verified Execution Results
- Dashboard synchronization completed.
- Simulated interaction failure and retry successful.
- Triple-click successful.
- Malformed transaction payload rejected.
- Five browser WebSocket frames intercepted.
- One browser-level frame dropped.
- Maven build successful.

## Important Implementation Limitations
- The first interaction failure is deliberately simulated; a real stale-element or canvas mismatch has not yet been demonstrated.
- Circuit-breaker exhaustion has not been separately tested.
- The exact 30–120 ms interaction window after skeleton disappearance has not yet been verified.
- Server-side jitter and packet drops are implemented separately from browser-level WebSocket interception.

## Conclusion
The project demonstrates an interactive transaction monitoring dashboard, simulated network instability, browser-level WebSocket interception, dynamic synchronization, retry-based interaction handling, and malformed payload validation using Java Playwright.
