package org.example.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.CompletionStage;
import java.util.ResourceBundle;
import java.util.Locale;

public class ChatController implements WebSocket.Listener {

    @FXML private TextArea chatArea;
    @FXML private TextField messageInput;
    private WebSocket webSocket;
    private String username;
    @FXML private Label chatUserLabel;
    @FXML private Button sendButton;

    public void initializeChat(String currentUsername, java.util.ResourceBundle bundle) {
        this.username = currentUsername;
        HttpClient client = HttpClient.newHttpClient();

        String prefix = (bundle != null) ? bundle.getString("chat.label.user") : "Chatting as: ";
        chatUserLabel.setText(prefix + currentUsername);
        // Connect to the backend WebSocket server
        client.newWebSocketBuilder()
                .buildAsync(URI.create("ws://localhost:8083"), this)
                .thenAccept(ws -> this.webSocket = ws);
    }

    @FXML
    private void sendMessage() {
        String text = messageInput.getText();
        if (!text.isEmpty() && webSocket != null) {
            // Send message formatted with sender's name
            webSocket.sendText(username + ": " + text, true);
            messageInput.clear();
        }
    }

    // Triggered automatically when the server broadcasts a message
    @Override
    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
        Platform.runLater(() -> {
            chatArea.appendText(data.toString() + "\n"); // Appends without refreshing!
        });
        return WebSocket.Listener.super.onText(webSocket, data, last);
    }
}