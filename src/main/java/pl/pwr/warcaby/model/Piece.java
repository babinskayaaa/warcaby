package pl.pwr.warcaby.model;

// Pion albo damka
public class Piece {
    private final Color color;
    private final boolean king;

    public Piece(Color color) {
        this(color, false);
    }

    public Piece(Color color, boolean king) {
        this.color = color;
        this.king = king;
    }

    public Color getColor() {
        return color;
    }

    public boolean isKing() {
        return king;
    }
}