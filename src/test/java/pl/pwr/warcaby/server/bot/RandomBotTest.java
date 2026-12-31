package pl.pwr.warcaby.server.bot;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import pl.pwr.warcaby.model.Move;

public class RandomBotTest {
    // Interfejs BotStrategy
    private final BotStrategy bot = new RandomBot();

    // Sprawdzamy, czy bot zawsze wybiera dozwolony ruch
    @Test
    void choosesMoveFromList() {
        // Tworzymy listę dozwolonych ruchów
        List<Move> moves = List.of(
                Move.parse("A3-B4"),
                Move.parse("C3-D4")
        );

        for (int i = 0; i < 100; i++) {
            // Sprawdzamy wybrany ruch
            assertTrue(moves.contains(bot.chooseMove(moves)));
        }
    }

    // Sprawdzamy sytuację, gdy bot nie ma dostępnych ruchów
    @Test
    void throwsWhenNoMoves() {
        // Tworzymy pustą listę
        assertThrows(
                IllegalArgumentException.class,
                () -> bot.chooseMove(List.of())
        );
    }
}