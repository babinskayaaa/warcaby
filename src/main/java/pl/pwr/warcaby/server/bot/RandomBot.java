package pl.pwr.warcaby.server.bot;

import java.util.List;
import java.util.Random;
import pl.pwr.warcaby.model.Move;

public class RandomBot implements BotStrategy {
    private final Random random = new Random();

    @Override
    public Move chooseMove(List<Move> legalMoves) {
        if (legalMoves.isEmpty()) {
            throw new IllegalArgumentException("Brak dozwolonych ruchów");
        }
        return legalMoves.get(random.nextInt(legalMoves.size()));
    }
}