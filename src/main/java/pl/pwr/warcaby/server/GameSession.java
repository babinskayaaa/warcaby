
package pl.pwr.warcaby.server;

import pl.pwr.warcaby.game.Game;
import pl.pwr.warcaby.game.GameListener;
import pl.pwr.warcaby.model.Color;
import pl.pwr.warcaby.model.Piece;
import pl.pwr.warcaby.model.Position;
import pl.pwr.warcaby.rules.MoveResult;
import pl.pwr.warcaby.model.Move;

// Dodajemy stany sesji
import pl.pwr.warcaby.server.state.SessionState;
import pl.pwr.warcaby.server.state.WaitingForPlayersState;
import pl.pwr.warcaby.server.state.WhiteTurnState;
import pl.pwr.warcaby.server.state.BlackTurnState;
import pl.pwr.warcaby.server.state.FinishedState;

public class GameSession implements GameListener {

    //Jedna sesja powinna obejmować jedną grę.
    private final Game game;

    //2 client handler Aby GameSession mógł wysyłać wiadomości do konkretnego gracza lub do obu graczy jednocześnie
    private final ClientHandler whitePlayer;
    private final ClientHandler blackPlayer;

    // Aktualny stan sesji
    private SessionState state = new WaitingForPlayersState();

    public GameSession(
            Game game,
            ClientHandler whitePlayer,
            ClientHandler blackPlayer
    ) {
        this.game = game;
        this.whitePlayer = whitePlayer;
        this.blackPlayer = blackPlayer;

        // Rejestrujemy GameSession jako słuchacza gry
        // Jeśli ruch jest poprawny, zostanie wykonany
        game.addListener(this);
    }

    // Rozpoczynamy grę po połączeniu obu graczy
    public synchronized void startGame() {
        state = new WhiteTurnState();
    }

    //metoda, która zwraca odpowiedni program obsługi w zależności od koloru
    //Jeśli grający białymi wykona niedozwolony ruch, serwer powinien wysłać komunikat INVALID tylko do tego gracza, a nie do obu graczy
    private ClientHandler getPlayer(Color color) {
        if (color == Color.WHITE) {
            return whitePlayer;
        }

        return blackPlayer;
    }

    public synchronized void handleMove(Color player, Move move) {
        // Przekazujemy ruch do aktualnego stanu sesji
        MoveResult result = state.handleMove(game, player, move);

        if (!result.isValid()) {
            getPlayer(player).sendMessage("INVALID " + result.getMessage());
            return;
        }

        // Zmieniamy stan sesji po poprawnym ruchu
        if (game.getCurrentTurn() == Color.WHITE) {
            state = new WhiteTurnState();
        } else {
            state = new BlackTurnState();
        }
    }

    //wysyłamy wiadomość, gdy gracz wykona ruch
    @Override
    public void onMoveMade(Move move, Color player) {

        String message = "MOVED " + player + " " + move;

        whitePlayer.sendMessage(message);
        blackPlayer.sendMessage(message);

        String boardMessage = "BOARD " + serializeBoard();

        whitePlayer.sendMessage(boardMessage);
        blackPlayer.sendMessage(boardMessage);

        //Zmień Current turn na kolor przeciwny – teraz kolej przypada drugiemu graczowi
        //pytamy logikę gry, do kogo właściwie należy kolejna tura
        Color nextPlayer = game.getCurrentTurn();

        getPlayer(nextPlayer).sendMessage("YOUR_TURN");
        getPlayer(nextPlayer.opposite()).sendMessage("OPPONENT_TURN");
    }

    //W Biały pionek
    //B Czarny pionek
    //. Pusta klatka
    // /-Separator linii planszy
    private String serializeBoard() {
        StringBuilder boardState = new StringBuilder();

        for (int row = 0; row < 8; row++) {

            if (row > 0) {
                boardState.append("/");
            }

            for (int col = 0; col < 8; col++) {

                Position position = new Position(col, row);
                Piece piece = game.getBoard().getPiece(position);

                if (piece == null) {
                    boardState.append(".");
                } else if (piece.getColor() == Color.WHITE) {
                    boardState.append("W");
                } else {
                    boardState.append("B");
                }
            }
        }

        return boardState.toString();
    }

    //Opponent left
    public synchronized void playerDisconnected(Color disconnectedPlayer) {

        // Zmieniamy stan sesji na zakończony
        state = new FinishedState();

        // Znajdujemy drugiego gracza
        Color opponentColor = disconnectedPlayer.opposite();

        // Informujemy przeciwnika o rozłączeniu
        getPlayer(opponentColor).sendMessage("OPPONENT_LEFT");

        System.out.println(
                disconnectedPlayer + " disconnected. " +
                        opponentColor + " was informed."
        );
    }

    public void playerReady(Color player) {
        getPlayer(player).sendMessage("BOARD " + serializeBoard());
        if (player == Color.WHITE) {
            getPlayer(player).sendMessage("YOUR_TURN");
        } else {
            getPlayer(player).sendMessage("OPPONENT_TURN");
        }
    }
}
