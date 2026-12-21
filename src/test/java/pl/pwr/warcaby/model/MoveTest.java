package pl.pwr.warcaby.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

class MoveTest {

    @Test
    void zwyklyRuchMaDwaPola() {
        Move move = Move.parse("C3-D4");
        assertEquals(Position.parse("C3"), move.getFrom());
        assertEquals(Position.parse("D4"), move.getTo());
        assertEquals(2, move.getPath().size());
    }

    @Test
    void ruchMozeBycCiagiemPol() {
        Move move = Move.parse("C3-E5-G7");
        assertEquals(List.of(Position.parse("C3"), Position.parse("E5"), Position.parse("G7")), move.getPath());
        assertEquals(Position.parse("C3"), move.getFrom());
        assertEquals(Position.parse("G7"), move.getTo());
    }

    @Test
    void toStringSklejaPolaMinusem() {
        assertEquals("C3-E5-G7", Move.parse("c3-e5-g7").toString());
    }

    @Test
    void takieSameRuchySaRowne() {
        assertEquals(Move.parse("C3-D4"), new Move(Position.parse("C3"), Position.parse("D4")));
        assertNotEquals(Move.parse("C3-D4"), Move.parse("C3-B4"));
    }

    @Test
    void ruchMusiMiecCoNajmniejDwaPola() {
        assertThrows(IllegalArgumentException.class, () -> Move.parse("C3"));
    }
}