package pl.pwr.warcaby.model;

public class Move {
    private final Position from; // skąd
    private final Position to;   // dokąd

    public Move(Position from, Position to) {
        this.from = from;
        this.to = to;
    }

    // zamienia tekst "A3-B4" na ruch
    public static Move parse(String text) {
        String[] parts = text.trim().split("-");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Move must have the format A3-B4");
        }
        return new Move(Position.parse(parts[0]), Position.parse(parts[1]));
    }

    public Position getFrom() {
        return from;
    }

    public Position getTo() {
        return to;
    }

    @Override
    public String toString() {
        return from + "-" + to;
    }
}