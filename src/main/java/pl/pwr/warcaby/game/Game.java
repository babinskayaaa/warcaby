package pl.pwr.warcaby.game;

import java.util.ArrayList;
import java.util.List;

import pl.pwr.warcaby.model.Board;
import pl.pwr.warcaby.model.Color;
import pl.pwr.warcaby.model.Move;
import pl.pwr.warcaby.rules.MoveResult;

// Gra – jedyne miejsce, przez które serwer komunikuje się z logiką.
// NA RAZIE przyjmuje każdy ruch; prawdziwe zasady dodamy później.
public class Game {
    private final Board board = new Board();
    private final List<GameListener> listeners = new ArrayList<>();
    private Color currentTurn = Color.WHITE; // zaczynają białe

    public MoveResult makeMove(Color player, Move move) {
        if (player != currentTurn) {
            return MoveResult.invalid("Teraz ruch gracza " + currentTurn);
        }

        currentTurn = currentTurn.opposite(); // zmiana tury

        for (GameListener listener : listeners) {
            listener.onMoveMade(move, player); // powiadom słuchaczy
        }
        return MoveResult.ok();
    }

    public void addListener(GameListener listener) {
        listeners.add(listener);
    }

    public Color getCurrentTurn() {
        return currentTurn;
    }

    public Board getBoard() {
        return board;
    }
}