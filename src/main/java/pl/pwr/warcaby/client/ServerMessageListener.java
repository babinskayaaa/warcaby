
package pl.pwr.warcaby.client;

import java.io.BufferedReader;
import java.io.IOException;

public class ServerMessageListener implements Runnable {

    private final BufferedReader reader;
    private final ConsoleUI consoleUI;

    public ServerMessageListener(
            BufferedReader reader,
            ConsoleUI consoleUI
    ) {
        this.reader = reader;
        this.consoleUI = consoleUI;
    }

    @Override
    public void run() {
        try {
            String message;

            while ((message = reader.readLine()) != null) {
                consoleUI.displayMessage(message);
            }

        } catch (IOException e) {
            System.out.println("Connection error: " + e.getMessage());

        } finally {
            consoleUI.displayMessage("SERVER_DISCONNECTED");
        }
    }
}
