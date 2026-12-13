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

// obsługuje komunikację między serwerem a konkretnym graczem
// (grającym białymi lub czarnymi) w ramach oddzielnego wątku

//Runnable umożliwia przekazanie obiektu obsługi do oddzielnego wątku
public class ClientHandler implements Runnable {

    private final Socket socket;
    private final Color color;

    public ClientHandler(Socket socket, Color color) {
        this.socket = socket;
        this.color = color;
    }

    //jest wykonywane równolegle dla białych i dla czarnych
    @Override
    public void run() {

        try (
                //strumień wejściowy
                //UTF-8 (aby uniknąć problemów ze znakami cyrylickimi lub polskimi)
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                socket.getInputStream(),
                                StandardCharsets.UTF_8
                        )
                );

                //strumień wyjściowy
                PrintWriter writer = new PrintWriter(
                        socket.getOutputStream(),
                        true
                )
        ) {


            writer.println("WELCOME " + color);

            System.out.println(color + " player connected.");

            while (true) {

                try {
                    //Metoda blokuje wątek i czeka, aż klient wyśle ​​ciąg znaków,
                    //a następnie przekształca tekst w obiekt polecenia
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

        } finally {  //Blok, który gwarantuje działanie przy każdym wyjściu try

            try {
                socket.close();
            } catch (IOException e) {
                System.out.println("Error closing client socket.");
            }
        }

        System.out.println(color + " connection closed.");
    }
}
