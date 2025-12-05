import java.io.*;
import java.net.*;

public class PeerHandler implements Runnable {
    private Socket socket;
    private Node node;
    private PrintWriter out;
    private BufferedReader in;

    public PeerHandler(Socket socket, Node node) {
        this.socket = socket;
        this.node = node;
    }

    @Override
    public void run() {
        try {
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                node.receiveMessage(inputLine, this);
            }
        } catch (IOException e) {
            System.err.println("Peer connection error: " + e.getMessage());
        } finally {
            close();
        }
    }

    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    public String getRemoteAddress() {
        try {
            if (socket != null && socket.getRemoteSocketAddress() != null) {
                return socket.getRemoteSocketAddress().toString();
            }
        } catch (Exception e) {
            // ignore
        }
        return "unknown";
    }

    private void close() {
        try {
            if (socket != null) socket.close();
            node.getPeers().remove(this);
        } catch (IOException e) {
            // Ignore
        }
    }
}
