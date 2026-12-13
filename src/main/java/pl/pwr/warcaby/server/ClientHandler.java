package pl.pwr.warcaby.server;

import pl.pwr.warcaby.model.Color;
import pl.pwr.warcaby.protocol.Command;
import pl.pwr.warcaby.protocol.MoveCommand;
import pl.pwr.warcaby.protocol.QuitCommand;
import pl.pwr.warcaby.protocol.Protocol;
import pl.pwr.warcaby.protocol.InvalidCommandException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

//отвечает за общение сервера с одним конкретным игроком (белым или черным) в отдельном потоке

//Runnable позволяет передать объект обработчика в отдельный поток
public class ClientHandler implements Runnable {

    private final Socket socket;
    private final Color color;

    public ClientHandler(Socket socket, Color color) {
        this.socket = socket;
        this.color = color;
    }

    //выполняется параллельно для белых и для черных
    @Override
    public void run() {

        try (
                //поток ввода
                //UTF-8 (чтобы не было проблем с кириллицей или польскими буквами)
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                socket.getInputStream(),
                                StandardCharsets.UTF_8
                        )
                );

                //поток вывода
                PrintWriter writer = new PrintWriter(
                        socket.getOutputStream(),
                        true
                )
        ) {


            writer.println("WELCOME " + color);

            System.out.println(color + " player connected.");

            while (true) {

                try {
                    //Метод блокирует поток и ждет, пока клиент пришлет строку,
                    //а затем превращает текст в объект команды
                    Command command = Protocol.readCommand(reader);

                    // null means that the connection was closed
                    if (command == null) {
                        break;
                    }

                    if (command instanceof MoveCommand) {

                        MoveCommand move = (MoveCommand) command;

                        System.out.println(
                                color + " wants to move from "
                                        + move.getFrom() + " to " + move.getTo()
                        );

                    } else if (command instanceof QuitCommand) {

                        System.out.println(color + " player wants to quit.");
                        break;
                    }

                } catch (InvalidCommandException e) {

                    writer.println("INVALID " + e.getMessage());
                }
            }

        } catch (IOException e) {

            System.out.println(color + " player disconnected.");

        } finally {  //Блок, который гарантированно сработает при любом выходе из try

            try {
                socket.close();
            } catch (IOException e) {
                System.out.println("Error closing client socket.");
            }
        }

        System.out.println(color + " connection closed.");
    }
}
