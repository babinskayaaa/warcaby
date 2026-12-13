package pl.pwr.warcaby.protocol;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class Protocol {

    public static void protocol(BufferedReader reader) {
        while (true) {
            System.out.println("Enter command:");

            try {
                Command command = readCommand(reader);

                if (command == null) {
                    break;
                }

                if (command instanceof MoveCommand) {
                    MoveCommand move = (MoveCommand) command;

                    System.out.println("From: " + move.getFrom());
                    System.out.println("To: " + move.getTo());

                } else if (command instanceof QuitCommand) {
                    System.out.println("Player wants to quit");
                    break;
                }

            } catch (InvalidCommandException ex) {
                System.out.println(ex.getMessage());

            } catch (IOException ex) {
                System.out.println("Error reading command");
                break;
            }
        }
    }


    public static Command readCommand(BufferedReader reader)
            throws IOException, InvalidCommandException {

        String line = reader.readLine();

        if (line == null) {
            return null;
        }

        Command command = parse(line);

        if (command == null) {
            throw new InvalidCommandException("Invalid command: " + line);
        }

        return command;
    }


    public static Command parse(String line) {

        //sprawdź, czy ciąg znaków jest pusty
        if (line == null || line.trim().isEmpty()) {
            return null;
        }

        //usuń spacje i podziel według nich
        String[] parts = line.trim().split("\\s+");

        String command = parts[0];

        if ("MOVE".equals(command)) {

            if (parts.length != 2) {
                return null;
            }

            if (!parts[1].matches("[A-H][1-8]-[A-H][1-8]")) {
                return null;
            }

            String[] coordinates = parts[1].split("-");

            return new MoveCommand(
                    coordinates[0],
                    coordinates[1]
            );
        }
        else if ("QUIT".equals(command)){

            if (parts.length != 1){
                return null;
            }

            return new QuitCommand();
        }
        return null;
    }

    //method overloading
    //Java zdecyduje, którą metodę wywołać, w zależności od typu argumentu
    public static void protocol(InputStream inputStream){
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream)
        );

        protocol(reader);
    }


    public static void main(String[] args) {
        protocol(System.in);
        //System.in - rzeczywisty użytkownik wprowadzi tekst za pomocą klawiatury
    }
}

