package pl.pwr.warcaby.protocol;

import java.io.BufferedReader;
import java.io.IOException;

public class Protocol {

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

}

