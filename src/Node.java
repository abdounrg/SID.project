import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class Node {
    private int port;
    private List<PeerHandler> peers;
    private List<String> history;
    private ServerSocket serverSocket;
    private boolean running;

    public Node(int port) {
        this.port = port;
        this.peers = new CopyOnWriteArrayList<>();
        this.history = new CopyOnWriteArrayList<>();
        this.running = true;
    }

    public void start() {
        new Thread(new ServerThread(this, port)).start();
        System.out.println("Node started on port " + port);
    }

    public void connectToPeer(String host, int port) {
        try {
            Socket socket = new Socket(host, port);
            PeerHandler peer = new PeerHandler(socket, this);
            peers.add(peer);
            new Thread(peer).start();
            System.out.println("Connected to peer: " + host + ":" + port);
        } catch (IOException e) {
            System.err.println("Failed to connect to peer: " + e.getMessage());
        }
    }

    public void broadcastMessage(String message) {
        history.add("Me: " + message);
        for (PeerHandler peer : peers) {
            peer.sendMessage(message);
        }
    }

    public void receiveMessage(String message, PeerHandler sender) {
        history.add("Peer: " + message);
        System.out.println("\n[New Message] " + message);
        System.out.print("> "); // Re-print prompt
    }

    public List<String> getHistory() {
        return history;
    }

    public List<PeerHandler> getPeers() {
        return peers;
    }

    public boolean isRunning() {
        return running;
    }
}
