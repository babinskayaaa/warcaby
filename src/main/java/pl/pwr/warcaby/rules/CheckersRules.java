package pl.pwr.warcaby.rules;

import java.util.ArrayList;
import java.util.List;

import pl.pwr.warcaby.model.Board;
import pl.pwr.warcaby.model.Color;
import pl.pwr.warcaby.model.Move;
import pl.pwr.warcaby.model.Piece;
import pl.pwr.warcaby.model.Position;

// Zasady 1-8: ruchy pionów i damek, bicie wielokrotne i przymus bicia
public class CheckersRules {

    private static final int[][] DIRECTIONS = {{1, 1}, {-1, 1}, {1, -1}, {-1, -1}};

    public List<Move> legalMoves(Board board, Color player) {
        List<Move> simpleMoves = new ArrayList<>();
        for (int col = 0; col < 8; col++) {
            for (int row = 0; row < 8; row++) {
                Position start = new Position(col, row);
                Piece piece = board.getPiece(start);
                if (piece == null || piece.getColor() != player) {
                    continue;
                }
                addSimpleMoves(board, piece, start, simpleMoves);
            }
        }
        return simpleMoves;
    }

    // zwykły ruch: pion o jedno pole do przodu, damka o dowolną liczbę wolnych pól
    private void addSimpleMoves(Board board, Piece piece, Position start, List<Move> result) {
        int forward = piece.getColor() == Color.WHITE ? 1 : -1;
        for (int[] dir : DIRECTIONS) {
            if (!piece.isKing() && dir[1] != forward) {
                continue;
            }
            int col = start.getCol() + dir[0];
            int row = start.getRow() + dir[1];
            while (isOnBoard(col, row) && board.isEmpty(new Position(col, row))) {
                result.add(new Move(start, new Position(col, row)));
                if (!piece.isKing()) {
                    break;
                }
                col += dir[0];
                row += dir[1];
            }
        }
    }

    private boolean isOnBoard(int col, int row) {
        return col >= 0 && col < 8 && row >= 0 && row < 8;
    }
}