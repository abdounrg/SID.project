# P2P Chat System Implementation Plan

## Goal
Create a lightweight distributed chat system where each user is an autonomous node in a P2P network, based on the provided project requirements.

## User Review Required
- **Language**: **Java**
- **Interface**: **CLI (Command Line Interface)**.
- **Networking**: Java `java.net.ServerSocket` and `java.net.Socket`.

## Proposed Changes

### Core System
#### [NEW] [P2PChat.java]src/P2PChat.java
Main entry point.
- `main(String[] args)`: Parses arguments (port), initializes the `Node`, and starts the CLI loop.

#### [NEW] [Node.java]src/Node.java
Represents the user/node.
- `start()`: Starts the `ServerThread`.
- `connectToPeer(String host, int port)`: Connects to a peer.
- `sendMessage(String message)`: Broadcasts or sends message to peers.
- `getHistory()`: Returns chat history.

#### [NEW] [ServerThread.java]src/ServerThread.java
- Listens on the specified port.
- Spawns `PeerHandler` threads for incoming connections.

#### [NEW] [PeerHandler.java]src/PeerHandler.java
- Manages communication with a specific connected peer (sending/receiving).

## File-by-file responsibilities (how each file works)

- `P2PChat.java`: The program entrypoint and interactive CLI.
    - main responsibilities:
        - Parses the command-line `port` argument and creates a `Node` on that port.
        - Calls `node.start()` which launches the `ServerThread` in a background thread.
        - Runs a user-facing REPL loop using `Scanner` that reads user input lines.
        - Interprets slash-commands (e.g. `/connect <host> <port>`, `/peers`, `/history`, `/exit`).
        - For non-command input it forwards the text to `node.broadcastMessage(...)` so it is sent to connected peers and appended to local history.

- `Node.java`: Represents the running local node and core state.
    - main responsibilities:
        - Holds the `port`, a thread-safe list of `PeerHandler` objects (`peers`), and chat `history`.
        - `start()`: Creates and starts the `ServerThread` so this node accepts incoming connections.
        - `connectToPeer(host, port)`: Initiates an outgoing `Socket` connection to another peer, wraps it in a `PeerHandler`, starts that handler thread, and stores it in `peers`.
        - `broadcastMessage(message)`: Appends the message to local `history` and calls `sendMessage(...)` on every connected `PeerHandler`.
        - `receiveMessage(message, sender)`: Called by `PeerHandler` when a message is received; appends to history and prints a notification to the CLI.
        - `getPeers()` and `getHistory()`: Accessors used by the CLI for `/peers` and `/history`.

- `ServerThread.java`: Listens for incoming TCP connections.
    - main responsibilities:
        - Opens a `ServerSocket` bound to the `Node`'s port and loops calling `accept()` while the node is running.
        - For each accepted `Socket`, constructs a `PeerHandler`, adds it to `node.getPeers()`, and starts a new thread for that handler.
        - Prints a console message for new connections and catches IO errors. The server thread runs in the background so the CLI remains responsive.

- `PeerHandler.java`: Manages a single peer connection (bi-directional).
    - main responsibilities:
        - Wraps a `Socket` and uses a `PrintWriter` (`out`) and `BufferedReader` (`in`) for text-based, line-delimited communication.
        - `run()`: Reads incoming lines in a loop using `in.readLine()` and forwards each received line to `node.receiveMessage(...)`.
        - `sendMessage(message)`: Sends a single line to the peer using `out.println(...)`.
        - `getRemoteAddress()`: Returns the peer's `Socket.getRemoteSocketAddress()` string so the server CLI can list who is connected.
        - `close()`: Closes the socket and removes itself from `node.getPeers()` when the remote side disconnects or an error occurs.

## How components interact (sequence)

1. User runs `java -cp bin P2PChat 5000` → `P2PChat.main()` constructs a `Node(5000)` and calls `node.start()`.
2. `Node.start()` starts `ServerThread` in a new thread; `ServerThread` opens a `ServerSocket` and waits in `accept()`.
3. When a remote peer connects (or when this node calls `connectToPeer()`), a `Socket` is created and a `PeerHandler` is spawned for that socket.
4. `PeerHandler.run()` listens for incoming text lines and calls `node.receiveMessage(...)` for each message received.
5. When the local user types text in the CLI, `P2PChat` calls `node.broadcastMessage(...)` which iterates `peers` and calls `peer.sendMessage(...)` on each `PeerHandler`.
6. Both incoming and outgoing messages are appended to `Node.history` so `/history` returns the recent conversation seen by that node.

## Commands recap (CLI)

- `/connect <host> <port>`: Open an outgoing connection to another node.
- `/peers`: Prints the number of connected peers and their remote socket addresses (added feature).
- `/history`: Prints the local chat history stored in `Node.history`.
- `/exit`: Exits the application (calls `System.exit(0)`).

If you'd like, I can also add timestamps, connection duration, or a JSON export for `/peers` — tell me which extra fields you want and I'll patch it.
## Verification Plan
### Manual Verification
1. **Compile**: `javac -d bin src/*.java`
2. **Start Nodes**:
    - Terminal 1: `java -cp bin P2PChat 5000`
    - Terminal 2: `java -cp bin P2PChat 5001`
3. **Connect**: In Terminal 1, run `/connect 127.0.0.1 5001`.
4. **Chat**:
    - Send "Hello from Node A" from Terminal 1.
    - Verify reception in Terminal 2.
    - Reply "Hello from Node B" from Terminal 2.
    - Verify reception in Terminal 1.
5. **Check History**: Run `/history` to verify logging.
