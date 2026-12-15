package pl.pwr.warcaby.client;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.io.StringReader;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ConsoleUITest {

    @Test
    public void shouldSendMoveToServer() {
        String input = "A3-B4\nQUIT\n";

        Scanner scanner = new Scanner(new StringReader(input));

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(output, true);

        ConsoleUI consoleUI = new ConsoleUI();

        // Tymczasowo podmieniamy wejście użytkownika
        consoleUI.start(writer, scanner);

        assertEquals(
                "MOVE A3-B4" + System.lineSeparator()
                        + "QUIT" + System.lineSeparator(),
                output.toString()
        );
    }
}
