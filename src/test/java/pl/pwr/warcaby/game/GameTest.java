package pl.pwr.warcaby.game;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import pl.pwr.warcaby.model.Board;
import pl.pwr.warcaby.model.Color;
import pl.pwr.warcaby.model.Move;
import pl.pwr.warcaby.model.Piece;
import pl.pwr.warcaby.model.Position;
import pl.pwr.warcaby.rules.CheckersRules;

class GameTest {

    @Test
    void zaczynajaBiale() {
        Game game = new Game();
        assertEquals(Color.WHITE, game.getCurrentTurn());
    }

    @Test
    void czarneNieMogaZaczac() {
        Game game = new Game();
        assertFalse(game.makeMove(Color.BLACK, Move.parse("B6-A5")).isValid());
    }

    @Test
    void turySaNaprzemienne() {
        Game game = new Game();
        assertTrue(game.makeMove(Color.WHITE, Move.parse("C3-D4")).isValid());
        assertEquals(Color.BLACK, game.getCurrentTurn());
        assertTrue(game.makeMove(Color.BLACK, Move.parse("B6-A5")).isValid());
        assertEquals(Color.WHITE, game.getCurrentTurn());
    }

    @Test
    void ruchPrzesuwaPiona() {
        Game game = new Game();
        game.makeMove(Color.WHITE, Move.parse("C3-D4"));
        assertTrue(game.getBoard().isEmpty(Position.parse("C3")));
        assertNotNull(game.getBoard().getPiece(Position.parse("D4")));
    }

    @Test
    void zlyRuchNicNieZmienia() {
        Game game = new Game();
        assertFalse(game.makeMove(Color.WHITE, Move.parse("C3-C4")).isValid());
        assertEquals(Color.WHITE, game.getCurrentTurn());
        assertNotNull(game.getBoard().getPiece(Position.parse("C3")));
    }

    @Test
    void bicieZdejmujePionPrzeciwnika() {
        Board board = new Board();
        board.placePiece(Position.parse("D4"), new Piece(Color.WHITE));
        board.placePiece(Position.parse("E5"), new Piece(Color.BLACK));
        Game game = new Game(board, new CheckersRules());

        assertTrue(game.makeMove(Color.WHITE, Move.parse("D4-F6")).isValid());

        assertTrue(board.isEmpty(Position.parse("E5")));
        assertNotNull(board.getPiece(Position.parse("F6")));
        assertEquals(0, board.countPieces(Color.BLACK));
    }

    @Test
    void sluchaczDostajeTylkoPoprawneRuchy() {
        Game game = new Game();
        List<Move> otrzymane = new ArrayList<>();
        game.addListener((move, player) -> otrzymane.add(move));

        game.makeMove(Color.WHITE, Move.parse("C3-C4")); // zły
        game.makeMove(Color.WHITE, Move.parse("C3-D4")); // dobry

        assertEquals(1, otrzymane.size());
        assertEquals("C3-D4", otrzymane.get(0).toString());
    }
}