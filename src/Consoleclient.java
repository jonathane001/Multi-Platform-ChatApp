import java.io.IOException;
import java.net.Socket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.Scanner;

class ConsoleClient {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int PORT = 59001;

    // Background thread to listen for incoming messages from the server
    private static class IncomingMessageHandler extends Thread {
        private BufferedReader reader;

        public IncomingMessageHandler(BufferedReader reader) {
            this.reader = reader;
        }

        @Override
        public void run() {
            String message;
            try {
                while ((message = reader.readLine()) != null) {
                    System.out.println(message);
                }
            } catch (IOException e) {
                System.out.println("Disconnected from server.");
            }
        }
    }

    public static void main(String[] args) {
        System.out.printf("Connecting to chat server at %s:%d...\n", SERVER_ADDRESS, PORT);

        Socket socket = null;
        PrintWriter writer = null;
        BufferedReader reader = null;

        try {
            // Connect to the server
            socket = new Socket(SERVER_ADDRESS, PORT);
            writer = new PrintWriter(socket.getOutputStream(), true);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // Start background thread to receive messages
            Thread incomingMessageHandler = new IncomingMessageHandler(reader);
            incomingMessageHandler.start();

            System.out.println("Connected! Type your messages below. Type QUIT to exit.");

            Scanner scanner = new Scanner(System.in);

            // Main thread handles user input and sends messages
            while (scanner.hasNextLine()) {
                String message = scanner.nextLine();

                if (message.equalsIgnoreCase("QUIT")) {
                    System.out.println("Leaving chat...");
                    break;
                }

                writer.println(message);
            }

        } catch (IOException e) {
            System.out.println("Error connecting to the server: " + e.getMessage());
        } finally {
            // Clean shutdown
            try {
                if (reader != null) reader.close();
                if (writer != null) writer.close();
                if (socket != null) socket.close();
            } catch (IOException e) {
                System.out.println("Error closing connection: " + e.getMessage());
            }
        }
    }
}
