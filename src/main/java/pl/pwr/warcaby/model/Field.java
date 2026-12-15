package pl.pwr.warcaby.model;

public class Field {
    private final Position position;
    private Piece piece;

    public Field(Position position) {
        this.position = position;
    }

    public Position getPosition() {
        return position;
    }

    public Piece getPiece() {
        return piece;
    }

    public void setPiece(Piece piece) {
        this.piece = piece;
    }

    public boolean isEmpty() {
        return piece == null;
    }

    // do gry używamy tylko ciemnych pól
    public boolean isDark() {
        return (position.getCol() + position.getRow()) % 2 == 0;
    }
}