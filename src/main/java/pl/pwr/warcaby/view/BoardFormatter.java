package pl.pwr.warcaby.view;

import pl.pwr.warcaby.model.Board;
import pl.pwr.warcaby.model.Color;
import pl.pwr.warcaby.model.Piece;
import pl.pwr.warcaby.model.Position;

// Zamienia planszę na tekst do wyświetlenia w konsoli
public class BoardFormatter {

    public static String format(Board board) {
        StringBuilder sb = new StringBuilder();
        sb.append("   A  B  C  D  E  F  G  H\n");

        // od rzędu 8 do 1, żeby białe były na dole
        for (int row = 7; row >= 0; row--) {
            sb.append(row + 1).append(" ");
            for (int col = 0; col < 8; col++) {
                Piece piece = board.getPiece(new Position(col, row));
                if (piece == null) {
                    sb.append(" . ");
                } else if (piece.getColor() == Color.WHITE) {
                    sb.append(" w ");
                } else {
                    sb.append(" b ");
                }
            }
            sb.append(" ").append(row + 1).append("\n");
        }

        sb.append("   A  B  C  D  E  F  G  H\n");
        return sb.toString();
    }
}