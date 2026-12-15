
package pl.pwr.warcaby.server;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class ServerTest {

    @Test
    void shouldAcceptTwoPlayersAndSendWelcomeMessages() throws Exception {
        // Znajdujemy wolny port
        int port;

        try (ServerSocket temporarySocket = new ServerSocket(0)) {
            port = temporarySocket.getLocalPort();
        }

        Server server = new Server(port);

        Thread serverThread = new Thread(server::start);
        serverThread.start();

        try (
                Socket whiteSocket = connectToServer(port);
                Socket blackSocket = connectToServer(port)
        ) {
            whiteSocket.setSoTimeout(2000);
            blackSocket.setSoTimeout(2000);

            BufferedReader whiteReader = new BufferedReader(
                    new InputStreamReader(
                            whiteSocket.getInputStream(),
                            StandardCharsets.UTF_8
                    )
            );

            BufferedReader blackReader = new BufferedReader(
                    new InputStreamReader(
                            blackSocket.getInputStream(),
                            StandardCharsets.UTF_8
                    )
            );

            PrintWriter whiteWriter = new PrintWriter(
                    whiteSocket.getOutputStream(), true
            );

            PrintWriter blackWriter = new PrintWriter(
                    blackSocket.getOutputStream(), true
            );

            // Pierwszy gracz powinien otrzymać WAIT
            assertEquals("WAIT", whiteReader.readLine());

            // Obaj gracze powinni otrzymać wiadomość WELCOME
            assertEquals("WELCOME WHITE", whiteReader.readLine());
            assertEquals("WELCOME BLACK", blackReader.readLine());

            // Kończymy połączenia
            whiteWriter.println("QUIT");
            blackWriter.println("QUIT");
        }
    }

    private Socket connectToServer(int port) throws IOException {
        IOException lastException = null;

        for (int i = 0; i < 50; i++) {
            try {
                return new Socket("localhost", port);
            } catch (IOException e) {
                lastException = e;

                try {
                    Thread.sleep(20);
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    throw new IOException("Connection interrupted", interruptedException);
                }
            }
        }

        throw lastException;
    }
}
