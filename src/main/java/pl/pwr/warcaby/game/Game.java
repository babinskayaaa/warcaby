package pl.pwr.warcaby.game;

import java.util.ArrayList;
import java.util.List;

import pl.pwr.warcaby.model.Board;
import pl.pwr.warcaby.model.Color;
import pl.pwr.warcaby.model.Move;
import pl.pwr.warcaby.model.Piece;
import pl.pwr.warcaby.model.Position;
import pl.pwr.warcaby.rules.CheckersRules;
import pl.pwr.warcaby.rules.MoveResult;
import pl.pwr.warcaby.rules.MoveValidator;

// Gra – jedyne miejsce, przez które serwer komunikuje się z logiką
public class Game {
    private final Board board;
    private final MoveValidator rules;
    private final List<GameListener> listeners = new ArrayList<>();
    private Color currentTurn = Color.WHITE; // zaczynają białe

    // zwykła gra: plansza początkowa i podstawowe zasady
    public Game() {
        this(Board.createInitial(), new CheckersRules());
    }
    // gra z własną planszą i zasadami (przydaje się w testach)
    public Game(Board board, MoveValidator rules) {
        this.board = board;
        this.rules = rules;
    }

    public synchronized MoveResult makeMove(Color player, Move move) {
        // 1. czy to tura tego gracza
        if (player != currentTurn) {
            return MoveResult.invalid("Not your turn. Current turn: " + currentTurn);
        }

        // 2. czy ruch jest zgodny z zasadami
        MoveResult result = rules.validate(board, move, player);
        if (!result.isValid()) {
            return result;
        }

        // 3. wykonanie ruchu: zbite piony znikają dopiero po całej sekwencji
        Piece piece = board.getPiece(move.getFrom());
        board.movePiece(move.getFrom(), move.getTo());
        for (Position captured : result.getCaptured()) {
            board.removePiece(captured);
        }
        promoteIfNeeded(piece, move.getTo());

        // 4. zmiana tury
        currentTurn = currentTurn.opposite();

        // 5. powiadomienie słuchaczy (np. serwera)
        for (GameListener listener : listeners) {
            listener.onMoveMade(move, player);
        }
        return result;
    }

        // wszystkie dozwolone ruchy gracza, który ma turę (dla GUI i bota)
    public synchronized List<Move> getLegalMoves() {
        return rules.legalMoves(board, currentTurn);
    }

    // pion, który kończy ruch na ostatnim rzędzie, zostaje damką
    private void promoteIfNeeded(Piece piece, Position to) {
        int lastRow = piece.getColor() == Color.WHITE ? 7 : 0;
        if (!piece.isKing() && to.getRow() == lastRow) {
            board.placePiece(to, new Piece(piece.getColor(), true));
        }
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