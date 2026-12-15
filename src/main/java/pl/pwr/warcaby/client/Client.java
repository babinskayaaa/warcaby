package pl.pwr.warcaby.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Client {

    private static final String HOST = "localhost";
    private static final int PORT = 5000;

    public void start() {
        try (Socket socket = new Socket(HOST, PORT)) {

            System.out.println("Connected to server.");

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                            socket.getInputStream(),
                            StandardCharsets.UTF_8
                    )
            );

            PrintWriter writer = new PrintWriter(
                    new OutputStreamWriter(
                            socket.getOutputStream(),
                            StandardCharsets.UTF_8
                    ),
                    true
            );

            ConsoleUI consoleUI = new ConsoleUI();

            // Osobny wątek odbiera wiadomości od serwera
            Thread listenerThread = new Thread(
                    new ServerMessageListener(reader, consoleUI)
            );

            listenerThread.start();

            // Główny wątek obsługuje wejście użytkownika
            consoleUI.start(writer);

        } catch (IOException e) {
            System.out.println("Cannot connect to server: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        Client client = new Client();
        client.start();
    }
}

