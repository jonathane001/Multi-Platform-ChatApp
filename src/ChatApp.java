import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatApp extends Application {

    private static final String SERVER_ADDRESS = "localhost";
    private static final int PORT = 59001;

    private Socket socket;
    private PrintWriter writer;
    private BufferedReader reader;

    private TextArea chatArea;
    private TextField inputField;
    private Button sendButton;

    @Override
    public void start(Stage primaryStage) {
        // Login screen where the user enters their name
        TextField nameField = new TextField();
        nameField.setPromptText("Enter your name");
        Button connectButton = new Button("Connect");
        Label statusLabel = new Label("Enter your name to join the chat.");

        VBox loginBox = new VBox(10, new Label("Your Name:"), nameField, connectButton, statusLabel);
        loginBox.setStyle("-fx-padding: 20;");

        Scene loginScene = new Scene(loginBox, 300, 200);

        // Chat screen with a message display area and input field
        chatArea = new TextArea();
        chatArea.setEditable(false);
        chatArea.setWrapText(true);

        inputField = new TextField();
        inputField.setPromptText("Type a message...");

        sendButton = new Button("Send");

        HBox inputBox = new HBox(10, inputField, sendButton);
        HBox.setHgrow(inputField, Priority.ALWAYS);

        BorderPane chatLayout = new BorderPane();
        chatLayout.setCenter(chatArea);
        chatLayout.setBottom(inputBox);

        Scene chatScene = new Scene(chatLayout, 500, 400);

        // When the user clicks Connect
        connectButton.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                statusLabel.setText("Please enter a name!");
                return;
            }

            try {
                // Connect to the server
                socket = new Socket(SERVER_ADDRESS, PORT);
                writer = new PrintWriter(socket.getOutputStream(), true);
                reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                // Read the server's prompt then send our name
                reader.readLine();
                writer.println(name);

                // Start listening for messages in the background
                startIncomingMessageThread();

                // Switch to the chat screen
                primaryStage.setScene(chatScene);
                primaryStage.setTitle("Chat - " + name);

            } catch (IOException ex) {
                statusLabel.setText("Could not connect to server.");
            }
        });

        // Send message on button click or pressing Enter
        sendButton.setOnAction(e -> sendMessage());
        inputField.setOnAction(e -> sendMessage());

        // Close the socket when the window is closed
        primaryStage.setOnCloseRequest(e -> {
            try {
                if (socket != null) socket.close();
            } catch (IOException ex) {
                System.out.println("Error closing connection: " + ex.getMessage());
            }
        });

        primaryStage.setTitle("Chat App");
        primaryStage.setScene(loginScene);
        primaryStage.show();
    }

    // Sends the message typed in the input field to the server
    private void sendMessage() {
        String message = inputField.getText().trim();
        if (!message.isEmpty() && writer != null) {
            writer.println(message);
            inputField.clear();
        }
    }

    // Background thread that listens for incoming messages from the server
    private void startIncomingMessageThread() {
        Thread incomingThread = new Thread(() -> {
            String message;
            try {
                while ((message = reader.readLine()) != null) {
                    // Must use Platform.runLater to update the UI from a background thread
                    final String finalMessage = message;
                    Platform.runLater(() -> chatArea.appendText(finalMessage + "\n"));
                }
            } catch (IOException e) {
                Platform.runLater(() -> chatArea.appendText("Disconnected from server.\n"));
            }
        });

        incomingThread.setDaemon(true); // thread closes when the app closes
        incomingThread.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}