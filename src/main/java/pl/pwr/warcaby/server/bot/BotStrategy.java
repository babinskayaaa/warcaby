package pl.pwr.warcaby.server.bot;

import java.util.List;
import java.util.Random;
import pl.pwr.warcaby.model.Move;

public interface BotStrategy {
    Move chooseMove(List<Move> legalMoves);
}