
package pl.pwr.warcaby.server;

import org.junit.jupiter.api.Test;

import pl.pwr.warcaby.game.Game;
import pl.pwr.warcaby.model.Board;
import pl.pwr.warcaby.model.Color;
import pl.pwr.warcaby.model.Move;
import pl.pwr.warcaby.model.Position;
import pl.pwr.warcaby.rules.MoveResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GameSessionTest {

    // Tworzymy przykładowy ruch z A3 na B4.
    private Move createMove() {
        return new Move(
                Position.parse("A3"),
                Position.parse("B4")
        );
    }

    // Testujemy obsługę niepoprawnego ruchu białego gracza.
    @Test
    void shouldSendInvalidMessageOnlyToWhitePlayer() {
        Game game = mock(Game.class);
        ClientHandler whitePlayer = mock(ClientHandler.class);
        ClientHandler blackPlayer = mock(ClientHandler.class);

        GameSession session = new GameSession(
                game, whitePlayer, blackPlayer
        );

        //STATE
        session.startGame();

        Move move = createMove();

        when(game.makeMove(Color.WHITE, move))
                .thenReturn(MoveResult.invalid("Invalid move"));

        session.handleMove(Color.WHITE, move);

        verify(whitePlayer).sendMessage("INVALID Invalid move");
        verifyNoInteractions(blackPlayer);
    }

    // Testujemy obsługę niepoprawnego ruchu czarnego gracza.
    @Test
    void shouldSendInvalidMessageOnlyToBlackPlayer() {
        Game game = mock(Game.class);
        ClientHandler whitePlayer = mock(ClientHandler.class);
        ClientHandler blackPlayer = mock(ClientHandler.class);

        GameSession session = new GameSession(
                game, whitePlayer, blackPlayer
        );

        //State
        session.startGame();

        Move move = createMove();

        when(game.makeMove(Color.BLACK, move))
                .thenReturn(MoveResult.invalid("Wrong turn"));

        session.handleMove(Color.BLACK, move);

        verify(blackPlayer).sendMessage("INVALID Wrong turn");
        verifyNoInteractions(whitePlayer);
    }

    // Testujemy przekazanie poprawnego ruchu do logiki gry.
    @Test
    void shouldForwardValidMoveToGame() {
        Game game = mock(Game.class);
        ClientHandler whitePlayer = mock(ClientHandler.class);
        ClientHandler blackPlayer = mock(ClientHandler.class);

        GameSession session = new GameSession(
                game, whitePlayer, blackPlayer
        );

        //STATE
        session.startGame();

        Move move = createMove();

        when(game.makeMove(Color.WHITE, move))
                .thenReturn(MoveResult.ok());

        session.handleMove(Color.WHITE, move);

        verify(game).makeMove(Color.WHITE, move);

        // Poprawny ruch nie powinien wysyłać komunikatu INVALID.
        verify(whitePlayer, never()).sendMessage(startsWith("INVALID"));
        verify(blackPlayer, never()).sendMessage(startsWith("INVALID"));
    }

    // Testujemy wysyłanie informacji o ruchu do obu graczy.
    @Test
    void shouldBroadcastMoveAndBoardToBothPlayers() {
        Game game = mock(Game.class);
        Board board = mock(Board.class);

        ClientHandler whitePlayer = mock(ClientHandler.class);
        ClientHandler blackPlayer = mock(ClientHandler.class);

        when(game.getBoard()).thenReturn(board);
        when(game.getCurrentTurn()).thenReturn(Color.BLACK);

        GameSession session = new GameSession(
                game, whitePlayer, blackPlayer
        );

        Move move = createMove();

        session.onMoveMade(move, Color.WHITE);

        String emptyBoard = String.join("/",
                java.util.Collections.nCopies(8, "........")
        );

        String movedMessage = "MOVED WHITE A3-B4";
        String boardMessage = "BOARD " + emptyBoard;

        verify(whitePlayer).sendMessage(movedMessage);
        verify(blackPlayer).sendMessage(movedMessage);

        verify(whitePlayer).sendMessage(boardMessage);
        verify(blackPlayer).sendMessage(boardMessage);
    }

    // Testujemy zmianę kolejki po wykonaniu ruchu.
    @Test
    void shouldNotifyPlayersAboutNextTurn() {
        Game game = mock(Game.class);
        Board board = mock(Board.class);

        ClientHandler whitePlayer = mock(ClientHandler.class);
        ClientHandler blackPlayer = mock(ClientHandler.class);

        when(game.getBoard()).thenReturn(board);
        when(game.getCurrentTurn()).thenReturn(Color.BLACK);

        GameSession session = new GameSession(
                game, whitePlayer, blackPlayer
        );

        session.onMoveMade(createMove(), Color.WHITE);

        verify(blackPlayer).sendMessage("YOUR_TURN");
        verify(whitePlayer).sendMessage("OPPONENT_TURN");
    }

    // Testujemy powiadomienie przeciwnika o rozłączeniu gracza.
    @Test
    void shouldNotifyOpponentWhenPlayerDisconnects() {
        Game game = mock(Game.class);
        ClientHandler whitePlayer = mock(ClientHandler.class);
        ClientHandler blackPlayer = mock(ClientHandler.class);

        GameSession session = new GameSession(
                game, whitePlayer, blackPlayer
        );

        session.playerDisconnected(Color.WHITE);

        verify(blackPlayer).sendMessage("OPPONENT_LEFT");
        verifyNoInteractions(whitePlayer);
    }

    // Testujemy rozłączenie czarnego gracza.
    @Test
    void shouldNotifyWhitePlayerWhenBlackDisconnects() {
        Game game = mock(Game.class);
        ClientHandler whitePlayer = mock(ClientHandler.class);
        ClientHandler blackPlayer = mock(ClientHandler.class);

        GameSession session = new GameSession(
                game, whitePlayer, blackPlayer
        );

        session.playerDisconnected(Color.BLACK);

        verify(whitePlayer).sendMessage("OPPONENT_LEFT");
        verifyNoInteractions(blackPlayer);
    }
}

