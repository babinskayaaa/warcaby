package pl.pwr.warcaby.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class BoardTest {

    @Test
    void naPoczatkuJestPo12Pionow() {
        Board board = Board.createInitial();
        assertEquals(12, board.countPieces(Color.WHITE));
        assertEquals(12, board.countPieces(Color.BLACK));
    }

    @Test
    void bialeStojaNaDoleACzarneNaGorze() {
        Board board = Board.createInitial();
        assertEquals(Color.WHITE, board.getPiece(Position.parse("A1")).getColor());
        assertEquals(Color.WHITE, board.getPiece(Position.parse("A3")).getColor());
        assertEquals(Color.BLACK, board.getPiece(Position.parse("B6")).getColor());
        assertEquals(Color.BLACK, board.getPiece(Position.parse("H8")).getColor());
    }

    @Test
    void jasnePolaSaPuste() {
        Board board = Board.createInitial();
        assertTrue(board.isEmpty(Position.parse("B1")));
        assertTrue(board.isEmpty(Position.parse("A2")));
    }

    @Test
    void srodkoweRzedySaPuste() {
        Board board = Board.createInitial();
        assertTrue(board.isEmpty(Position.parse("B4")));
        assertTrue(board.isEmpty(Position.parse("A5")));
    }

    @Test
    void przesuniecieePionaDziala() {
        Board board = Board.createInitial();
        board.movePiece(Position.parse("A3"), Position.parse("B4"));
        assertTrue(board.isEmpty(Position.parse("A3")));
        assertEquals(Color.WHITE, board.getPiece(Position.parse("B4")).getColor());
    }
}