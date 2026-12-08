package pl.pwr.warcaby.game;

import pl.pwr.warcaby.model.Color;
import pl.pwr.warcaby.model.Move;

// "Słuchacz" gry – dostaje informację o każdym wykonanym ruchu
public interface GameListener {
    void onMoveMade(Move move, Color player);
}