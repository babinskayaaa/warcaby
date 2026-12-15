
package pl.pwr.warcaby.client;

import pl.pwr.warcaby.model.Board;

import java.io.PrintWriter;
import java.util.Scanner;

import pl.pwr.warcaby.model.Color;
import pl.pwr.warcaby.model.Piece;
import pl.pwr.warcaby.model.Position;
import pl.pwr.warcaby.view.BoardFormatter;

public class ConsoleUI {

    public void start(PrintWriter writer) {
        start(writer, new Scanner(System.in));
    }

    public void start(PrintWriter writer, Scanner scanner) {

        System.out.println("Enter your move (A3-B4) or QUIT:");

        while (scanner.hasNextLine()) {

            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("QUIT")) {
                writer.println("QUIT");
                break;
            }

            // Pozwalamy wpisać ruch z MOVE lub bez niego
            if (input.toUpperCase().startsWith("MOVE ")) {
                input = input.substring(5).trim();
            }

            if (input.matches("(?i)[A-H][1-8]-[A-H][1-8]")) {
                writer.println("MOVE " + input.toUpperCase());
            } else {
                System.out.println(
                        "Invalid format. Use A3-B4 or QUIT."
                );
            }
        }
    }

    public void displayMessage(String message) {

        if (message.equals("SERVER_DISCONNECTED")) {
            System.out.println("Server disconnected.");
            return;
        }

        if (message.startsWith("BOARD ")) {
            displayBoard(message.substring(6));
            return;
        }

        if (message.startsWith("WELCOME ")) {
            System.out.println("You are playing as " + message.substring(8));
            return;
        }

        if (message.equals("WAIT")) {
            System.out.println("Waiting for another player...");
            return;
        }

        if (message.equals("YOUR_TURN")) {
            System.out.println("Your turn!");
            return;
        }

        if (message.equals("OPPONENT_TURN")) {
            System.out.println("Waiting for opponent's move...");
            return;
        }

        if (message.startsWith("MOVED ")) {
            System.out.println("Move made: " + message.substring(6));
            return;
        }

        if (message.startsWith("INVALID ")) {
            System.out.println("Invalid move: " + message.substring(8));
            return;
        }

        if (message.equals("OPPONENT_LEFT")) {
            System.out.println("Your opponent left the game.");
            return;
        }

        System.out.println(message);
    }

    // Odtwarzamy planszę z tekstu od serwera i wyświetlamy przez BoardFormatter
    private void displayBoard(String text) {
        String[] rows = text.split("/");
        Board board = new Board();
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                char c = rows[row].charAt(col);
                if (c == 'W') {
                    board.placePiece(new Position(col, row), new Piece(Color.WHITE));
                } else if (c == 'B') {
                    board.placePiece(new Position(col, row), new Piece(Color.BLACK));
                }
            }
        }
        System.out.println();
        System.out.println(BoardFormatter.format(board));
    }
}
