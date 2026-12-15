package pl.pwr.warcaby.server;

import org.junit.jupiter.api.Test;

import pl.pwr.warcaby.model.Color;
import pl.pwr.warcaby.model.Move;
import pl.pwr.warcaby.model.Position;

import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import java.io.BufferedReader;
import java.io.InputStreamReader;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class ClientHandlerTest {

    @Test
    public void shouldForwardMoveToGameSession() throws Exception {
        // Tworzymy połączenie między klientem i serwerem
        try (ServerSocket serverSocket = new ServerSocket(0)) {

            Socket clientSocket = new Socket(
                    "localhost",
                    serverSocket.getLocalPort()
            );

            Socket serverSideSocket = serverSocket.accept();

            // Tworzymy atrapę sesji gry
            GameSession gameSession = mock(GameSession.class);

            ClientHandler handler = new ClientHandler(
                    serverSideSocket,
                    Color.WHITE
            );

            handler.setGameSession(gameSession);

            // Uruchamiamy obsługę klienta w osobnym wątku
            Thread handlerThread = new Thread(handler);
            handlerThread.start();

            PrintWriter writer = new PrintWriter(
                    clientSocket.getOutputStream(),
                    true,
                    StandardCharsets.UTF_8
            );

            // Wysyłamy ruch i kończymy połączenie
            writer.println("MOVE A3-B4");
            writer.println("QUIT");

            // Czekamy na zakończenie obsługi klienta
            handlerThread.join(2000);

            assertFalse(handlerThread.isAlive());

            // Sprawdzamy, czy ruch został przekazany do sesji
            org.mockito.ArgumentCaptor<Move> moveCaptor =
                    org.mockito.ArgumentCaptor.forClass(Move.class);

            verify(gameSession).handleMove(
                    eq(Color.WHITE),
                    moveCaptor.capture()
            );

            Move receivedMove = moveCaptor.getValue();

            assertEquals(new Position(0, 2), receivedMove.getFrom());
            assertEquals(new Position(1, 3), receivedMove.getTo());

            clientSocket.close();
        }
    }


    @Test
    public void shouldSendInvalidMessageAndContinue() throws Exception {
        try (ServerSocket serverSocket = new ServerSocket(0)) {

            Socket clientSocket = new Socket(
                    "localhost",
                    serverSocket.getLocalPort()
            );

            Socket serverSideSocket = serverSocket.accept();

            ClientHandler handler = new ClientHandler(
                    serverSideSocket,
                    Color.WHITE
            );

            handler.setGameSession(mock(GameSession.class));

            Thread handlerThread = new Thread(handler);
            handlerThread.start();

            // Odczytujemy wiadomości serwera
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                            clientSocket.getInputStream(),
                            StandardCharsets.UTF_8
                    )
            );

            PrintWriter writer = new PrintWriter(
                    clientSocket.getOutputStream(),
                    true,
                    StandardCharsets.UTF_8
            );

            // Odczytujemy wiadomość powitalną
            assertEquals("WELCOME WHITE", reader.readLine());

            // Wysyłamy niepoprawną komendę
            writer.println("HELLO");

            String response = reader.readLine();

            assertTrue(response.startsWith("INVALID "));

            // Kończymy połączenie
            writer.println("QUIT");

            handlerThread.join(2000);

            assertFalse(handlerThread.isAlive());

            clientSocket.close();
        }
    }


    @Test
    public void shouldNotifyGameSessionWhenClientDisconnects() throws Exception {
        try (ServerSocket serverSocket = new ServerSocket(0)) {

            Socket clientSocket = new Socket(
                    "localhost",
                    serverSocket.getLocalPort()
            );

            Socket serverSideSocket = serverSocket.accept();

            GameSession gameSession = mock(GameSession.class);

            ClientHandler handler = new ClientHandler(
                    serverSideSocket,
                    Color.WHITE
            );

            handler.setGameSession(gameSession);

            Thread handlerThread = new Thread(handler);
            handlerThread.start();

            // Zamykamy połączenie bez wysyłania QUIT
            clientSocket.close();

            handlerThread.join(2000);

            assertFalse(handlerThread.isAlive());

            // Sprawdzamy, czy sesja otrzymała informację o rozłączeniu
            verify(gameSession).playerDisconnected(Color.WHITE);
        }
    }


    @Test
    public void shouldNotifyGameSessionWhenPlayerQuits() throws Exception {
        try (ServerSocket serverSocket = new ServerSocket(0)) {

            Socket clientSocket = new Socket(
                    "localhost",
                    serverSocket.getLocalPort()
            );

            Socket serverSideSocket = serverSocket.accept();

            GameSession gameSession = mock(GameSession.class);

            ClientHandler handler = new ClientHandler(
                    serverSideSocket,
                    Color.BLACK
            );

            handler.setGameSession(gameSession);

            Thread handlerThread = new Thread(handler);
            handlerThread.start();

            PrintWriter writer = new PrintWriter(
                    clientSocket.getOutputStream(),
                    true,
                    StandardCharsets.UTF_8
            );

            // Gracz kończy grę
            writer.println("QUIT");

            handlerThread.join(2000);

            assertFalse(handlerThread.isAlive());

            // Sprawdzamy, czy powiadomienie wysłano dokładnie raz
            verify(gameSession, times(1)).playerDisconnected(Color.BLACK);

            clientSocket.close();
        }
    }


    @Test
    public void shouldHandleQuitWhenGameSessionIsNull() throws Exception {
        try (ServerSocket serverSocket = new ServerSocket(0)) {

            Socket clientSocket = new Socket(
                    "localhost",
                    serverSocket.getLocalPort()
            );

            Socket serverSideSocket = serverSocket.accept();

            ClientHandler handler = new ClientHandler(
                    serverSideSocket,
                    Color.WHITE
            );

            Thread handlerThread = new Thread(handler);
            handlerThread.start();

            PrintWriter writer = new PrintWriter(
                    clientSocket.getOutputStream(),
                    true,
                    StandardCharsets.UTF_8
            );

            writer.println("QUIT");

            handlerThread.join(2000);

            assertFalse(handlerThread.isAlive());

            clientSocket.close();
        }
    }


}
