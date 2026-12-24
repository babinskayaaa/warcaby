package pl.pwr.warcaby.rules;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import pl.pwr.warcaby.model.Board;
import pl.pwr.warcaby.model.Color;
import pl.pwr.warcaby.model.Move;
import pl.pwr.warcaby.model.Piece;
import pl.pwr.warcaby.model.Position;

class CheckersRulesTest {

    private final CheckersRules rules = new CheckersRules();

    private void pion(Board board, String field, Color color) {
        board.placePiece(Position.parse(field), new Piece(color));
    }

    private void damka(Board board, String field, Color color) {
        board.placePiece(Position.parse(field), new Piece(color, true));
    }

    @Test
    void naPoczatkuBialeMaja7Ruchow() {
        assertEquals(7, rules.legalMoves(Board.createInitial(), Color.WHITE).size());
    }

    @Test
    void pionIdzieTylkoDoPrzodu() {
        Board board = new Board();
        pion(board, "D4", Color.WHITE);
        assertEquals(List.of(Move.parse("D4-E5"), Move.parse("D4-C5")), rules.legalMoves(board, Color.WHITE));
    }

    @Test
    void czarnyPionIdzieWDol() {
        Board board = new Board();
        pion(board, "D4", Color.BLACK);
        assertEquals(List.of(Move.parse("D4-E3"), Move.parse("D4-C3")), rules.legalMoves(board, Color.BLACK));
    }

    @Test
    void damkaChodziODowolnaLiczbePolWeWszystkichKierunkach() {
        Board board = new Board();
        damka(board, "D4", Color.WHITE);
        List<Move> moves = rules.legalMoves(board, Color.WHITE);
        assertEquals(13, moves.size());
        assertTrue(moves.contains(Move.parse("D4-H8")));
        assertTrue(moves.contains(Move.parse("D4-A1")));
    }

    @Test
    void damkaZatrzymujeSiePrzedWlasnymPionem() {
        Board board = new Board();
        damka(board, "A1", Color.WHITE);
        pion(board, "D4", Color.WHITE);
        List<Move> moves = rules.legalMoves(board, Color.WHITE);
        assertTrue(moves.contains(Move.parse("A1-C3")));
        assertFalse(moves.contains(Move.parse("A1-E5")));
    }

    //bicie
    @Test
    void bicieDoPrzodu() {
        Board board = new Board();
        pion(board, "D4", Color.WHITE);
        pion(board, "E5", Color.BLACK);
        assertEquals(List.of(Move.parse("D4-F6")), rules.legalMoves(board, Color.WHITE));
    }

    @Test
    void bicieDoTylu() {
        Board board = new Board();
        pion(board, "D4", Color.WHITE);
        pion(board, "C3", Color.BLACK);
        assertEquals(List.of(Move.parse("D4-B2")), rules.legalMoves(board, Color.WHITE));
    }

    @Test
    void bicieJestObowiazkowe() {
        Board board = new Board();
        pion(board, "D4", Color.WHITE);
        pion(board, "E5", Color.BLACK);
        pion(board, "A3", Color.WHITE);
        List<Move> moves = rules.legalMoves(board, Color.WHITE);
        assertEquals(List.of(Move.parse("D4-F6")), moves);
        assertFalse(moves.contains(Move.parse("A3-B4")));
    }

    @Test
    void nieMoznaBicSwojegoPiona() {
        Board board = new Board();
        pion(board, "D4", Color.WHITE);
        pion(board, "E5", Color.WHITE);
        assertFalse(rules.legalMoves(board, Color.WHITE).contains(Move.parse("D4-F6")));
    }

    @Test
    void damkaBijeZDalekaILadujeNaDowolnymWolnymPolu() {
        Board board = new Board();
        damka(board, "A1", Color.WHITE);
        pion(board, "D4", Color.BLACK);
        assertEquals(List.of(Move.parse("A1-E5"), Move.parse("A1-F6"), Move.parse("A1-G7"), Move.parse("A1-H8")),
                rules.legalMoves(board, Color.WHITE));
    }

    @Test
    void damkaNieMozePrzeskoczycDwochPionowNaraz() {
        Board board = new Board();
        damka(board, "A1", Color.WHITE);
        pion(board, "C3", Color.BLACK);
        pion(board, "D4", Color.BLACK);
        assertFalse(rules.legalMoves(board, Color.WHITE).contains(Move.parse("A1-E5")));
    }

    //bicie wielokrotne

    @Test
    void bicieWielokrotne() {
        Board board = new Board();
        pion(board, "C3", Color.WHITE);
        pion(board, "D4", Color.BLACK);
        pion(board, "F6", Color.BLACK);
        assertEquals(List.of(Move.parse("C3-E5-G7")), rules.legalMoves(board, Color.WHITE));
    }

    @Test
    void nieMoznaPrzerwacBiciaWielokrotnego() {
        Board board = new Board();
        pion(board, "C3", Color.WHITE);
        pion(board, "D4", Color.BLACK);
        pion(board, "F6", Color.BLACK);
        assertFalse(rules.legalMoves(board, Color.WHITE).contains(Move.parse("C3-E5")));
    }

    @Test
    void trzebaWybracBicieZNajwiekszaLiczbaPionow() {
        Board board = new Board();
        pion(board, "C3", Color.WHITE);
        pion(board, "B4", Color.BLACK);
        pion(board, "D4", Color.BLACK);
        pion(board, "F6", Color.BLACK);
        assertEquals(List.of(Move.parse("C3-E5-G7")), rules.legalMoves(board, Color.WHITE));
    }

    @Test
    void damkaBijeWielokrotnie() {
        Board board = new Board();
        damka(board, "A1", Color.WHITE);
        pion(board, "C3", Color.BLACK);
        pion(board, "F6", Color.BLACK);
        List<Move> moves = rules.legalMoves(board, Color.WHITE);
        assertTrue(moves.contains(Move.parse("A1-E5-G7")));
        assertFalse(moves.contains(Move.parse("A1-D4")));
    }

    @Test
    void nieMoznaPrzeskoczycDwaRazyTegoSamegoPiona() {
        Board board = new Board();
        damka(board, "A1", Color.WHITE);
        pion(board, "C3", Color.BLACK);
        List<Move> moves = rules.legalMoves(board, Color.WHITE);
        assertTrue(moves.contains(Move.parse("A1-D4")));
        assertFalse(moves.contains(Move.parse("A1-D4-A1")));
    }

    //sprawdzanie ruchu – validate

    @Test
    void poprawnyRuchPrzechodzi() {
        MoveResult result = rules.validate(Board.createInitial(), Move.parse("C3-D4"), Color.WHITE);
        assertTrue(result.isValid());
        assertFalse(result.isCapture());
    }

    @Test
    void nieMoznaRuszycPustegoPola() {
        MoveResult result = rules.validate(Board.createInitial(), Move.parse("D4-E5"), Color.WHITE);
        assertFalse(result.isValid());
        assertEquals("No piece on field D4", result.getMessage());
    }

    @Test
    void nieMoznaRuszycCudzegoPiona() {
        MoveResult result = rules.validate(Board.createInitial(), Move.parse("B6-A5"), Color.WHITE);
        assertFalse(result.isValid());
        assertEquals("This is not your piece", result.getMessage());
    }

    @Test
    void niedozwolonyRuchJestOdrzucany() {
        Board board = new Board();
        pion(board, "D4", Color.WHITE);
        MoveResult result = rules.validate(board, Move.parse("D4-C3"), Color.WHITE);
        assertFalse(result.isValid());
        assertEquals("Illegal move", result.getMessage());
    }

    @Test
    void zwyklyRuchGdyJestBicieJestOdrzucany() {
        Board board = new Board();
        pion(board, "D4", Color.WHITE);
        pion(board, "E5", Color.BLACK);
        pion(board, "A3", Color.WHITE);
        MoveResult result = rules.validate(board, Move.parse("A3-B4"), Color.WHITE);
        assertFalse(result.isValid());
        assertEquals("You must capture the maximum number of pieces", result.getMessage());
    }

    @Test
    void validateZwracaWszystkieZbitePiony() {
        Board board = new Board();
        pion(board, "C3", Color.WHITE);
        pion(board, "D4", Color.BLACK);
        pion(board, "F6", Color.BLACK);
        MoveResult result = rules.validate(board, Move.parse("C3-E5-G7"), Color.WHITE);
        assertTrue(result.isValid());
        assertEquals(List.of(Position.parse("D4"), Position.parse("F6")), result.getCaptured());
    }

    @Test
    void damkaZbijaZDaleka() {
        Board board = new Board();
        damka(board, "A1", Color.WHITE);
        pion(board, "D4", Color.BLACK);
        MoveResult result = rules.validate(board, Move.parse("A1-G7"), Color.WHITE);
        assertTrue(result.isValid());
        assertEquals(List.of(Position.parse("D4")), result.getCaptured());
    }
}