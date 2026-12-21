package pl.pwr.warcaby.rules;

import java.util.List;

import pl.pwr.warcaby.model.Board;
import pl.pwr.warcaby.model.Color;
import pl.pwr.warcaby.model.Move;
import pl.pwr.warcaby.model.Piece;
import pl.pwr.warcaby.model.Position;

// Zasady 1-4: ruch piona do przodu o jedno pole i pojedyncze bicie
public class BasicRules implements MoveValidator {

    @Override
    public MoveResult validate(Board board, Move move, Color player) {
        Position from = move.getFrom();
        Position to = move.getTo();
        Piece piece = board.getPiece(from);

        //na polu startowym musi być nasz pion
        if (piece == null) {
            return MoveResult.invalid("No piece on field " + from);
        }
        if (piece.getColor() != player) {
            return MoveResult.invalid("This is not your piece");
        }

        //pole docelowe musi być wolne
        if (!board.isEmpty(to)) {
            return MoveResult.invalid("Field " + to + " is occupied");
        }

        // o ile pól się przesuwamy
        int dCol = to.getCol() - from.getCol();
        int dRow = to.getRow() - from.getRow();

        // kierunek "do przodu": białe w górę (+1), czarne w dół (-1)
        int forward = (player == Color.WHITE) ? 1 : -1;

        //zwykły ruch: jedno pole po przekątnej do przodu
        if (Math.abs(dCol) == 1 && dRow == forward) {
            return MoveResult.ok();
        }

        //bicie: skok o dwa pola po przekątnej (do przodu lub do tyłu)
        if (Math.abs(dCol) == 2 && Math.abs(dRow) == 2) {
            Position middle = new Position(from.getCol() + dCol / 2, from.getRow() + dRow / 2);
            Piece jumped = board.getPiece(middle);
            if (jumped != null && jumped.getColor() != player) {
            return MoveResult.capture(List.of(middle));            }
            return MoveResult.invalid("You can only jump over an opponent's piece");
        }

        return MoveResult.invalid("Illegal move");
    }
}