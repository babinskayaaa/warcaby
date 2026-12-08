package pl.pwr.warcaby.model;

// Pion na planszy
public class Piece {
    private final Color color;

    public Piece(Color color) {
        this.color = color;
    }

    public Color getColor() {
        return color;
    }
}