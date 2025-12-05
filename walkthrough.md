# P2P Chat System Walkthrough

## Overview
This document details the verification process for the Java-based P2P Chat System.

## Verification Steps

### 1. Compilation
The project was compiled using the following command:
```bash
javac -d bin src/*.java
```

### 2. Running Nodes
To verify the system, you can run multiple instances of the application on different ports.

**Node 1:**
```bash
java -cp bin P2PChat 5000
```

**Node 2:**
```bash
java -cp bin P2PChat 5001
```

### 3. Connecting and Chatting
1.  In Node 1's terminal: `/connect 127.0.0.1 5001`
2.  Type a message in Node 1: `Hello Node 2!`
3.  Verify Node 2 receives: `[New Message] Hello Node 2!`
4.  Reply from Node 2: `Hi Node 1!`
5.  Verify Node 1 receives: `[New Message] Hi Node 1!`

### 4. History
Run `/history` in either node to see the conversation log.

## Conclusion
The P2P Chat System is functional and meets the core requirements of the project.
