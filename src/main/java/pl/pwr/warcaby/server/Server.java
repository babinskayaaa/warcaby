
package pl.pwr.warcaby.server;

import pl.pwr.warcaby.game.Game;
import pl.pwr.warcaby.model.Color;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    private static final int PORT = 5000;

    //aby mogli podłączyć własny port (w celach testowych)
    private final int port;

    public Server() {
        this(PORT);
    }

    public Server(int port) {
        this.port = port;
    }
    public void start() {
        //otwiera port, do którego inne programy mogą się łączyć z serwerem
        try (ServerSocket serverSocket = new ServerSocket(port)) {

            System.out.println("Server started on port " + PORT);
            System.out.println("Waiting for players...");

            // First player
            //Serwer oczekuje na połączenie. Do momentu połączenia się
            //klienta wykonywanie kodu w tym miejscu jest wstrzymane
            Socket whiteSocket = serverSocket.accept();
            System.out.println("First player connected.");

            // Inform the first player that they must wait
            PrintWriter whiteWriter =
                    new PrintWriter(whiteSocket.getOutputStream(), true);
            whiteWriter.println("WAIT");

            // Second player
            Socket blackSocket = serverSocket.accept();
            System.out.println("Second player connected.");

            // Create handlers
            ClientHandler whitePlayer =
                    new ClientHandler(whiteSocket, Color.WHITE);

            ClientHandler blackPlayer =
                    new ClientHandler(blackSocket, Color.BLACK);

            //oba programy obsługi będą odwoływać się do tej samej sesji,
            //a sesja będzie odwoływać się do tej samej gry
            Game game = new Game();

            GameSession gameSession = new GameSession(
                    game,
                    whitePlayer,
                    blackPlayer
            );

            //STATE
            whitePlayer.setGameSession(gameSession);
            blackPlayer.setGameSession(gameSession);

            // Rozpoczynamy partię
            gameSession.startGame();

            // Start separate threads
            // Każdy gracz jest obsługiwany niezależnie. Jeśli jeden z graczy wyśle polecenie,
            // serwer nadal może odczytywać wiadomości drugiej strony
            new Thread(whitePlayer).start();
            new Thread(blackPlayer).start();

            System.out.println("Both players connected. Game can start!");

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        Server server = new Server();
        server.start();
    }
}

// TODO: Nie przetestowali scenariusza, w którym pierwszy gracz rozłącza się, zanim drugi gracz się połączy