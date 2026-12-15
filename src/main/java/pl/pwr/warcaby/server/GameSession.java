package pl.pwr.warcaby.server;

import pl.pwr.warcaby.game.Game;
import pl.pwr.warcaby.game.GameListener;
import pl.pwr.warcaby.model.Color;
import pl.pwr.warcaby.model.Piece;
import pl.pwr.warcaby.model.Position;
import pl.pwr.warcaby.rules.MoveResult;

import pl.pwr.warcaby.model.Move;

public class GameSession implements GameListener {

    //одна сессия должна работать с одной игрой
    private final Game game;

    //2 client handler Чтобы GameSession могла отправлять сообщения конкретному игроку или сразу обоим
    private final ClientHandler whitePlayer;
    private final ClientHandler blackPlayer;

    public GameSession(
            Game game,
            ClientHandler whitePlayer,
            ClientHandler blackPlayer
    ) {
        this.game = game;
        this.whitePlayer = whitePlayer;
        this.blackPlayer = blackPlayer;

        // Rejestrujemy GameSession jako słuchacza gry
        // если ход правильный выполнится
        game.addListener(this);
    }

    //метод, который по цвету возвращает соответствующий обработчик
    //если белый игрок сделал неправильный ход, сервер должен отправить INVALID только ему, а не обоим игрокам
    private ClientHandler getPlayer(Color color) {
        if (color == Color.WHITE) {
            return whitePlayer;
        }

        return blackPlayer;
    }

    public void handleMove(Color player, Move move) {
        // Przekazujemy ruch do logiki gry
        // передаем игре 2 аргумента: кто делает ход, и какой ход
        MoveResult result = game.makeMove(player, move);

        if (!result.isValid()) {
            getPlayer(player).sendMessage("INVALID " + result.getMessage());
        }
        // если ход правильный выполнится game.addListener(this);
    }

    //пишем сообщение когда игрок походил
    @Override
    public void onMoveMade(Move move, Color player) {

        String message = "MOVED " + player + " " + move;

        whitePlayer.sendMessage(message);
        blackPlayer.sendMessage(message);

        String boardMessage = "BOARD " + serializeBoard();

        whitePlayer.sendMessage(boardMessage);
        blackPlayer.sendMessage(boardMessage);

        //меняем Current turn на противоположный цвет - ход другого игрока
        //спрашиваем у игровой логики, кому действительно принадлежит следующий ход
        Color nextPlayer = game.getCurrentTurn();

        getPlayer(nextPlayer).sendMessage("YOUR_TURN");
        getPlayer(nextPlayer.opposite()).sendMessage("OPPONENT_TURN");
    }

    //W	Белая шашка
    //B	Чёрная шашка
    //.	Пустая клетка
    //Разделитель строк доски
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
    public void playerDisconnected(Color disconnectedPlayer) {

        // Znajdujemy drugiego gracza
        Color opponentColor = disconnectedPlayer.opposite();

        // Informujemy przeciwnika o rozłączeniu
        getPlayer(opponentColor).sendMessage("OPPONENT_LEFT");

        System.out.println(
                disconnectedPlayer + " disconnected. " +
                        opponentColor + " was informed."
        );
    }
}