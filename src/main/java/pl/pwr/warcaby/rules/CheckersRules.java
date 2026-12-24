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

    // jeśli jest bicie, dozwolone są tylko bicia z największą liczbą zbitych pionów
    public List<Move> legalMoves(Board board, Color player) {
        List<Move> captures = new ArrayList<>();
        List<Move> simpleMoves = new ArrayList<>();
        for (int col = 0; col < 8; col++) {
            for (int row = 0; row < 8; row++) {
                Position start = new Position(col, row);
                Piece piece = board.getPiece(start);
                if (piece == null || piece.getColor() != player) {
                    continue;
                }
                // pion na czas szukania znika z pola startowego, bo je opuszcza
                board.removePiece(start);
                List<Position> path = new ArrayList<>();
                path.add(start);
                findCaptures(board, piece, path, new ArrayList<>(), captures);
                board.placePiece(start, piece);
                addSimpleMoves(board, piece, start, simpleMoves);
            }
        }
        if (captures.isEmpty()) {
            return simpleMoves;
        }
        return longest(captures);
    }

    // tylko ruchy z najdłuższą drogą, czyli z największą liczbą zbitych pionów
    private List<Move> longest(List<Move> captures) {
        int max = 0;
        for (Move move : captures) {
            max = Math.max(max, move.getPath().size());
        }
        List<Move> result = new ArrayList<>();
        for (Move move : captures) {
            if (move.getPath().size() == max) {
                result.add(move);
            }
        }
        return result;
    }
    
    // szuka wszystkich ciągów bić; zbite piony zostają na planszy do końca ruchu
    private void findCaptures(Board board, Piece piece, List<Position> path,
                              List<Position> captured, List<Move> result) {
        Position current = path.get(path.size() - 1);
        boolean canContinue = false;
        for (int[] dir : DIRECTIONS) {
            Position victim = findVictim(board, piece, current, dir, captured);
            if (victim == null) {
                continue;
            }
            for (Position landing : findLandings(board, piece, victim, dir)) {
                canContinue = true;
                path.add(landing);
                captured.add(victim);
                findCaptures(board, piece, path, captured, result);
                path.remove(path.size() - 1);
                captured.remove(captured.size() - 1);
            }
        }
        if (!canContinue && !captured.isEmpty()) {
            result.add(new Move(path));
        }
    }

    // pion przeciwnika, którego można przeskoczyć w danym kierunku (albo null)
    private Position findVictim(Board board, Piece piece, Position from, int[] dir, List<Position> captured) {
        int col = from.getCol() + dir[0];
        int row = from.getRow() + dir[1];
        if (piece.isKing()) {
            while (isOnBoard(col, row) && board.isEmpty(new Position(col, row))) {
                col += dir[0];
                row += dir[1];
            }
        }
        if (!isOnBoard(col, row)) {
            return null;
        }
        Position position = new Position(col, row);
        Piece other = board.getPiece(position);
        if (other == null || other.getColor() == piece.getColor() || captured.contains(position)) {
            return null;
        }
        return position;
    }

    // wolne pola za zbijanym pionem: pion ląduje tuż za nim, damka na dowolnym wolnym polu
    private List<Position> findLandings(Board board, Piece piece, Position victim, int[] dir) {
        List<Position> landings = new ArrayList<>();
        int col = victim.getCol() + dir[0];
        int row = victim.getRow() + dir[1];
        while (isOnBoard(col, row) && board.isEmpty(new Position(col, row))) {
            landings.add(new Position(col, row));
            if (!piece.isKing()) {
                break;
            }
            col += dir[0];
            row += dir[1];
        }
        return landings;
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