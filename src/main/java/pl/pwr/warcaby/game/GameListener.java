package pl.pwr.warcaby.game;

import pl.pwr.warcaby.model.Color;
import pl.pwr.warcaby.model.Move;

// "Słuchacz" gry – dostaje informację o wykonanym ruchu i o końcu gry
public interface GameListener {
    void onMoveMade(Move move, Color player);

    default void onGameOver(GameStatus status) {
    }
}