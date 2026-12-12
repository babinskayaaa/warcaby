package pl.pwr.warcaby.view;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import pl.pwr.warcaby.model.Board;

class BoardFormatterTest {

    @Test
    void planszaPoczatkowaWygladaPoprawnie() {
        String expected =
                "   A  B  C  D  E  F  G  H\n" +
                "8  .  b  .  b  .  b  .  b  8\n" +
                "7  b  .  b  .  b  .  b  .  7\n" +
                "6  .  b  .  b  .  b  .  b  6\n" +
                "5  .  .  .  .  .  .  .  .  5\n" +
                "4  .  .  .  .  .  .  .  .  4\n" +
                "3  w  .  w  .  w  .  w  .  3\n" +
                "2  .  w  .  w  .  w  .  w  2\n" +
                "1  w  .  w  .  w  .  w  .  1\n" +
                "   A  B  C  D  E  F  G  H\n";
        assertEquals(expected, BoardFormatter.format(Board.createInitial()));
    }

    @Test
    void pustaPlanszaNieMaPionow() {
        String text = BoardFormatter.format(new Board());
        assertFalse(text.contains("w"));
        assertFalse(text.contains(" b "));
    }
}