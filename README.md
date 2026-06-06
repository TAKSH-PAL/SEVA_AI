# SEVA - iQOO Hackathon 2026 Core Interface (Android Side)

SEVA (Smartphone Assistant Interface) is the phone side of a cross-device intelligent pipeline designed for the **iQOO Hackathon 2026**. 

The smartphone captures speech or text input, performs fast on-device semantic intent mapping, synchronizes states, and leverages the laptop as the computation engine to deploy cooperating multi-agent nodes.

---

## 📱 Features Built

- **Premium iQOO Inspired Theme**: Tech-centric absolute black obsidian layouts with energetic electric-orange accents.
- **Hybrid Speech Engine**: Incorporates native Android `SpeechRecognizer` with automatic transition to high-fidelity audio stream simulation if hardware microphones are unavailable.
- **Cooperating Agent Pipeline**: Displays live stages of **Scout (Search)**, **Planner (Strategy)**, **Coder (Engine)**, **Reviewer (Safety)**, and **Scribe (Documentation)**.
- **Double-Safe Local Parser**: On-device keyword segmenter parses tasks, target topics, timeline constraints, and programming languages directly from sentence flows.
- **Local Datastore Settings**: Save laptop host base URLs/IPs and dynamically transition between Offline Mock Mode and Real WebSocket Connection Mode.
- **Structured Result Cards**: Implements beautiful Material 3 layouts displaying explanations, monospace code snippets with copy actions, alarms, and source references.

---

## 🔌 Cross-Device Backend Integration Contract

To connect the laptop engine to SEVA, run your laptop server on the same local Wi-Fi region and configure SEVA inside the Settings page with your laptop's local IP (e.g., `192.168.1.134:8000`).

### 1. HTTP Server Check
*   **Path**: `GET /health`
*   **Response**: `200 OK` (plain string `"healthy"` or matching response)

### 2. Live Agent Streaming Connection (WebSocket)
*   **WebSocket Path**: `WS /ws`
*   **Initial User Handshake payload** (sent by SEVA when first connected):
    ```json
    {
      "utterance": "Explain semaphore, code python at 22:00",
      "intent": {
        "tasks": ["EXPLAIN", "CODE", "REMIND"],
        "topic": "Semaphore",
        "due": "22:00",
        "language": "python"
      }
    }
    ```
*   **Server Progress Event foot-print** (Streamed continuously by your Python/Node backend to update SEVA's progress bars):
    ```json
    {
      "phase": "STREAMING",
      "agents": [
        { "type": "SCOUT", "label": "Scout (Sources)", "state": "DONE", "message": "Indexed local files for Semaphore locks" },
        { "type": "PLANNER", "style": "Planner (Tasks)", "state": "RUNNING", "message": "Structuring code strategy..." },
        { "type": "CODER", "label": "Coder (Engine)", "state": "PENDING", "message": "Waiting..." },
        { "type": "REVIEWER", "label": "Reviewer (Quality)", "state": "PENDING", "message": "Waiting..." },
        { "type": "SCRIBE", "label": "Scribe (Formatter)", "state": "PENDING", "message": "Waiting..." }
      ],
      "partialExplanation": "A semaphore coordinates thread tasks using simple increments and decrements..."
    }
    ```
*   **Final Compiled Outcome payload** (Streamed once the agents are finished):
    ```json
    {
      "phase": "DONE",
      "agents": [
        { "type": "SCOUT", "label": "Scout (Sources)", "state": "DONE", "message": "Sources verified." },
        { "type": "PLANNER", "label": "Planner (Tasks)", "state": "DONE", "message": "Strategy verified." },
        { "type": "CODER", "label": "Coder (Engine)", "state": "DONE", "message": "Formulated scripts." },
        { "type": "REVIEWER", "label": "Reviewer (Quality)", "state": "DONE", "message": "Zero deadlock bugs found." },
        { "type": "SCRIBE", "label": "Scribe (Formatter)", "state": "DONE", "message": "Completed guide." }
      ],
      "result": {
        "explanation": "A Semaphore is a synchronization primitive that limits concurrent access to a resource using counter limits.",
        "code": "import threading\nsem = threading.Semaphore(2)\n...",
        "language": "python",
        "reminder": {
          "set": true,
          "at": "22:00",
          "label": "Review research on locks: Semaphore"
        },
        "sources": [
          "Python Concurrent Package Hand-guide",
          "Dijkstra Semaphore Concepts"
        ],
        "review": "High concurrency rating. Thread integrity: 100%"
      }
    }
    ```

---

## 🐍 Laptop Mock Server Implementation
Here is a fast FastAPI server configuration scripts you can execute on your laptop instantly to start sending dynamic streaming data into the mobile SEVA interface:

```python
import asyncio
import json
from fastapi import FastAPI, WebSocket, WebSocketDisconnect

app = FastAPI()

@app.get("/health")
def health_check():
    return "healthy"

@app.websocket("/ws")
async def websocket_endpoint(websocket: WebSocket):
    await websocket.accept()
    try:
        # 1. Listen for user client command
        data = await websocket.receive_text()
        command = json.loads(data)
        utterance = command.get("utterance", "")
        language = command.get("intent", {}).get("language", "kotlin")
        
        # 2. Re-route and stream steps sequentially
        agents = [
            {"type": "SCOUT", "label": "Scout (Sources)", "state": "RUNNING", "message": "Searching..."}
        ]
        
        # Sent progress update
        await websocket.send_json({"phase": "STREAMING", "agents": agents})
        await asyncio.sleep(1.0)
        
        # Scribe complete
        agents[0]["state"] = "DONE"
        agents[0]["message"] = "Found 2 files."
        await websocket.send_json({"phase": "STREAMING", "agents": agents})
        
        # Emit final completed result
        final_payload = {
            "phase": "DONE",
            "agents": agents,
            "result": {
                "explanation": f"Processed: '{utterance}'. This is a live lock stream compiled on your laptop.",
                "code": "print('Hello SEVA!')",
                "language": language,
                "reminder": {
                    "set": True,
                    "at": "22:00",
                    "label": f"Study research: {utterance}"
                },
                "sources": ["Laptop Local API Stream"],
                "review": "Verified by Laptop Compilers."
            }
        }
        await websocket.send_json(final_payload)
    except WebSocketDisconnect:
        print("Disconnected")
```
