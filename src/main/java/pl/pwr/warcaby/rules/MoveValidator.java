package pl.pwr.warcaby.rules;

import java.util.List;

import pl.pwr.warcaby.model.Board;
import pl.pwr.warcaby.model.Color;
import pl.pwr.warcaby.model.Move;

// Zasady gry – sprawdzają ruch i podają wszystkie dozwolone ruchy gracza
public interface MoveValidator {
    MoveResult validate(Board board, Move move, Color player);

    List<Move> legalMoves(Board board, Color player);
}