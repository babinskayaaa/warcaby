package pl.pwr.warcaby.game;

import pl.pwr.warcaby.model.Color;

//Stan partii
public enum GameStatus {
    IN_PROGRESS, WHITE_WON, BLACK_WON, DRAW;

    public static GameStatus wonBy(Color color) {
        return color == Color.WHITE ? WHITE_WON : BLACK_WON;
    }
}