package pl.pwr.warcaby.protocol;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class Protocol {

    public static void protocol(){
        try{
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(System.in)
            );

            System.out.println("Enter command:");
            String line = reader.readLine();

            Command command = parse(line);

            if (command == null) {
                System.out.println("Invalid command");
            } else if (command instanceof MoveCommand) {
                MoveCommand move = (MoveCommand) command;
                //polimorfizm

                System.out.println("From: " + move.getFrom());
                System.out.println("To: " + move.getTo());
            } else if (command instanceof QuitCommand) {
                System.out.println("Player wants to quit" );
                }
            } catch (IOException ex) {
            System.out.println("Error reading command");
        }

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

            String[] coordinates = parts[1].split("-");

            if (!parts[1].matches("[A-H][1-8]-[A-H][1-8]")) {
                return null;
            }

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

    public static void main(String[] args) {
        protocol();
    }
}

