package pl.pwr.warcaby.game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
    private static final int DRAW_KING_MOVES = 15;
    private static final int DRAW_REPETITIONS = 3;

    private final Board board;
    private final MoveValidator rules;
    private final List<GameListener> listeners = new ArrayList<>();
    private Color currentTurn = Color.WHITE;
    private GameStatus status = GameStatus.IN_PROGRESS;
    private int kingMovesWithoutCapture = 0;
    private final Map<String, Integer> positionCount = new HashMap<>();

    // zwykła gra: plansza początkowa i zasady warcabów
    public Game() {
        this(Board.createInitial(), new CheckersRules());
    }

    // gra z własną planszą i zasadami (przydaje się w testach)
    public Game(Board board, MoveValidator rules) {
        this.board = board;
        this.rules = rules;
        rememberPosition();
    }

    public synchronized MoveResult makeMove(Color player, Move move) {
        if (status != GameStatus.IN_PROGRESS) {
            return MoveResult.invalid("The game is over");
        }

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

        // licznik do remisu: ruchy damek bez bicia
        if (piece.isKing() && !result.isCapture()) {
            kingMovesWithoutCapture++;
        } else {
            kingMovesWithoutCapture = 0;
        }

        // 4. zmiana tury
        currentTurn = currentTurn.opposite();

        // 5. powiadomienie słuchaczy (np. serwera)
        for (GameListener listener : listeners) {
            listener.onMoveMade(move, player);
        }

        // 6. czy gra się skończyła
        checkGameOver();
        return result;
    }

    // poddanie partii – wygrywa przeciwnik
    public synchronized void resign(Color player) {
        if (status == GameStatus.IN_PROGRESS) {
            finish(GameStatus.wonBy(player.opposite()));
        }
    }

    // wszystkie dozwolone ruchy gracza, który ma turę (dla GUI i bota)
    public synchronized List<Move> getLegalMoves() {
        if (status != GameStatus.IN_PROGRESS) {
            return List.of();
        }
        return rules.legalMoves(board, currentTurn);
    }

    // pion, który kończy ruch na ostatnim rzędzie, zostaje damką
    private void promoteIfNeeded(Piece piece, Position to) {
        int lastRow = piece.getColor() == Color.WHITE ? 7 : 0;
        if (!piece.isKing() && to.getRow() == lastRow) {
            board.placePiece(to, new Piece(piece.getColor(), true));
        }
    }

    // przegrana: brak pionów albo ruchów; remis: 15 ruchów damek bez bicia albo 3 powtórzenia
    private void checkGameOver() {
        if (rules.legalMoves(board, currentTurn).isEmpty()) {
            finish(GameStatus.wonBy(currentTurn.opposite()));
        } else if (kingMovesWithoutCapture >= DRAW_KING_MOVES) {
            finish(GameStatus.DRAW);
        } else if (rememberPosition() >= DRAW_REPETITIONS) {
            finish(GameStatus.DRAW);
        }
    }

    // zapamiętuje układ planszy i zwraca, ile razy już wystąpił
    private int rememberPosition() {
        String key = board.snapshot() + currentTurn;
        int count = positionCount.getOrDefault(key, 0) + 1;
        positionCount.put(key, count);
        return count;
    }

    private void finish(GameStatus result) {
        status = result;
        for (GameListener listener : listeners) {
            listener.onGameOver(result);
        }
    }

    public void addListener(GameListener listener) {
        listeners.add(listener);
    }

    public Color getCurrentTurn() {
        return currentTurn;
    }

    public GameStatus getStatus() {
        return status;
    }

    public Board getBoard() {
        return board;
    }
}