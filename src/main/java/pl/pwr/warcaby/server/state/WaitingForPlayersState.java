package pl.pwr.warcaby.server.state;

import pl.pwr.warcaby.game.Game;
import pl.pwr.warcaby.model.Color;
import pl.pwr.warcaby.model.Move;
import pl.pwr.warcaby.rules.MoveResult;

public class WaitingForPlayersState implements SessionState {

    @Override
    public MoveResult handleMove(Game game, Color player, Move move) {
        return MoveResult.invalid("Waiting for another player.");
    }
}
