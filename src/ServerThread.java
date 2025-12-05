import java.io.*;
import java.net.*;

public class ServerThread implements Runnable {
    private Node node;
    private int port;

    public ServerThread(Node node, int port) {
        this.node = node;
        this.port = port;
    }

    @Override
    public void run() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (node.isRunning()) {
                Socket clientSocket = serverSocket.accept();
                PeerHandler peer = new PeerHandler(clientSocket, node);
                node.getPeers().add(peer);
                new Thread(peer).start();
                System.out.println("\n[System] New peer connected: " + clientSocket.getInetAddress());
                System.out.print("> ");
            }
        } catch (IOException e) {
            if (node.isRunning()) {
                System.err.println("Server error: " + e.getMessage());
            }
        }
    }
}
