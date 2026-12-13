
package pl.pwr.warcaby.server;

import pl.pwr.warcaby.model.Color;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    private static final int PORT = 5000;

    public void start() {
        //открывает порт, на котором другие программы смогут подключаться к серверу
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("Server started on port " + PORT);
            System.out.println("Waiting for players...");

            // First player
            //Сервер ждёт подключения. Пока клиент не подключится, выполнение этой строки блокируется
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

            // Start separate threads
            //Каждый игрок обслуживается независимо. Если один игрок отправляет команду,
            // сервер всё равно может читать сообщения второго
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
