package pl.pwr.warcaby.rules;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import pl.pwr.warcaby.model.Board;
import pl.pwr.warcaby.model.Color;
import pl.pwr.warcaby.model.Move;
import pl.pwr.warcaby.model.Piece;
import pl.pwr.warcaby.model.Position;

class BasicRulesTest {

    private final BasicRules rules = new BasicRules();

    //zwykłe ruchy

    @Test
    void bialyMozeIscDoPrzodu() {
        Board board = Board.createInitial();
        MoveResult result = rules.validate(board, Move.parse("C3-D4"), Color.WHITE);
        assertTrue(result.isValid());
    }

    @Test
    void czarnyMozeIscDoPrzodu() {
        Board board = Board.createInitial();
        MoveResult result = rules.validate(board, Move.parse("B6-A5"), Color.BLACK);
        assertTrue(result.isValid());
    }

    @Test
    void nieMoznaIscDoTylu() {
        Board board = new Board();
        board.placePiece(Position.parse("D4"), new Piece(Color.WHITE));
        MoveResult result = rules.validate(board, Move.parse("D4-C3"), Color.WHITE);
        assertFalse(result.isValid());
    }

    @Test
    void nieMoznaIscProsto() {
        Board board = new Board();
        board.placePiece(Position.parse("D4"), new Piece(Color.WHITE));
        MoveResult result = rules.validate(board, Move.parse("D4-D5"), Color.WHITE);
        assertFalse(result.isValid());
    }

    @Test
    void nieMoznaIscNaZajetePole() {
        Board board = Board.createInitial();
        MoveResult result = rules.validate(board, Move.parse("B2-C3"), Color.WHITE);
        assertFalse(result.isValid());
    }

    @Test
    void nieMoznaRuszycPustegoPola() {
        Board board = Board.createInitial();
        MoveResult result = rules.validate(board, Move.parse("D4-E5"), Color.WHITE);
        assertFalse(result.isValid());
    }

    @Test
    void nieMoznaRuszycCudzegoPiona() {
        Board board = Board.createInitial();
        MoveResult result = rules.validate(board, Move.parse("B6-A5"), Color.WHITE);
        assertFalse(result.isValid());
    }

    //bicie

    @Test
    void biciDoPrzodu() {
        Board board = new Board();
        board.placePiece(Position.parse("D4"), new Piece(Color.WHITE));
        board.placePiece(Position.parse("E5"), new Piece(Color.BLACK));
        MoveResult result = rules.validate(board, Move.parse("D4-F6"), Color.WHITE);
        assertTrue(result.isValid());
        assertEquals(List.of(Position.parse("E5")), result.getCaptured());    }

    @Test
    void bicieDoTylu() {
        Board board = new Board();
        board.placePiece(Position.parse("D4"), new Piece(Color.WHITE));
        board.placePiece(Position.parse("C3"), new Piece(Color.BLACK));
        MoveResult result = rules.validate(board, Move.parse("D4-B2"), Color.WHITE);
        assertTrue(result.isValid());
        assertEquals(List.of(Position.parse("C3")), result.getCaptured());    }

    @Test
    void nieMoznaBicSwojegoPiona() {
        Board board = new Board();
        board.placePiece(Position.parse("D4"), new Piece(Color.WHITE));
        board.placePiece(Position.parse("E5"), new Piece(Color.WHITE));
        MoveResult result = rules.validate(board, Move.parse("D4-F6"), Color.WHITE);
        assertFalse(result.isValid());
    }

    @Test
    void nieMoznaSkakacNadPustymPolem() {
        Board board = new Board();
        board.placePiece(Position.parse("D4"), new Piece(Color.WHITE));
        MoveResult result = rules.validate(board, Move.parse("D4-F6"), Color.WHITE);
        assertFalse(result.isValid());
    }
}