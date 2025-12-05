import java.util.Scanner;

public class P2PChat {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java P2PChat <port>");
            return;
        }

        int port = Integer.parseInt(args[0]);
        Node node = new Node(port);
        node.start();

        Scanner scanner = new Scanner(System.in);
        System.out.println("Welcome to P2P Chat! Type '/help' for commands.");

        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine();

            if (input.startsWith("/")) {
                String[] parts = input.split(" ", 3);
                String command = parts[0];

                switch (command) {
                    case "/connect":
                        if (parts.length < 3) {
                            System.out.println("Usage: /connect <host> <port>");
                        } else {
                            node.connectToPeer(parts[1], Integer.parseInt(parts[2]));
                        }
                        break;
                    case "/peers":
                        System.out.println("Connected peers: " + node.getPeers().size());
                        int idx = 1;
                        for (PeerHandler peer : node.getPeers()) {
                            System.out.println(" " + idx + ". " + peer.getRemoteAddress());
                            idx++;
                        }
                        break;
                    case "/history":
                        System.out.println("--- Chat History ---");
                        for (String msg : node.getHistory()) {
                            System.out.println(msg);
                        }
                        System.out.println("--------------------");
                        break;
                    case "/exit":
                        System.out.println("Exiting...");
                        System.exit(0);
                        break;
                    case "/help":
                        System.out.println("Commands:");
                        System.out.println("  /connect <host> <port> - Connect to a peer");
                        System.out.println("  /peers                 - List connected peers");
                        System.out.println("  /history               - Show chat history");
                        System.out.println("  /exit                  - Exit the application");
                        break;
                    default:
                        System.out.println("Unknown command.");
                }
            } else {
                node.broadcastMessage(input);
            }
        }
    }
}
