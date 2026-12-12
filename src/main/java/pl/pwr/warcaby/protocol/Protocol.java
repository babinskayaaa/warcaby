package pl.pwr.warcaby.protocol;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class Protocol {

    public static void protocol(){
        try{
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(System.in) //преобразовываем ввод в символы
            );

            System.out.println("Enter command:");
            String line = reader.readLine();

            //возвращает null, если поток закончился и больше нечего читать
            if (line == null || line.trim().isEmpty()) {
                System.out.println("Empty command");
                return;
            }

            //sprawdź, czy ciąg znaków jest pusty
            if (line.trim().isEmpty()) {
                System.out.println("Empty command");
                return;
            }

            //usuń spacje i podziel według nich
            String[] parts = line.trim().split("\\s+");
            String command = parts[0];

            // sprawdź liczbę części
            if ("MOVE".equals(command)) {
                if (parts.length == 2) {
                    System.out.println("Command: " + command);
                    String argument = parts[1];
                    if (argument.matches("[A-H][1-8]-[A-H][1-8]")) {
                        System.out.println("Valid MOVE format");
                        System.out.println("Argument: " + argument);
                    } else {
                        System.out.println("Invalid move coordinates");
                    }
                } else {
                    System.out.println("Invalid MOVE format");
                }
            } else if ("QUIT".equals(command)) {
                // QUIT nie może zawierać argumentów
                if (parts.length == 1) {
                    System.out.println("Command: " + command);
                    System.out.println("Player wants to quit");
                    // TODO: obsługa polecenia QUIT
                } else {
                    System.out.println("Invalid QUIT format");
                }
            } else {
                System.out.println("Unknown command");
            }

        } catch (IOException e) {
            System.out.println("Error reading command");
        }

    }

    public static void main(String[] args) {
        protocol();
    }
}
