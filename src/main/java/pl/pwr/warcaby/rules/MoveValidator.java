package pl.pwr.warcaby.rules;

import pl.pwr.warcaby.model.Board;
import pl.pwr.warcaby.model.Color;
import pl.pwr.warcaby.model.Move;

// Zasady gry – sprawdzają, czy ruch jest dozwolony
public interface MoveValidator {
    MoveResult validate(Board board, Move move, Color player);
}