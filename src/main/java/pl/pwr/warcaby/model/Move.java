package pl.pwr.warcaby.model;

import java.util.ArrayList;
import java.util.List;

// Ruch jako droga po polach, np. A3-B4 albo przy biciu wielokrotnym C3-E5-G7
public class Move {
    private final List<Position> path;

    public Move(Position from, Position to) {
        this(List.of(from, to));
    }

    public Move(List<Position> path) {
        if (path.size() < 2) {
            throw new IllegalArgumentException("Move must have at least two fields");
        }
        this.path = List.copyOf(path);
    }

    public static Move parse(String text) {
        String[] parts = text.trim().split("-");
        if (parts.length < 2) {
            throw new IllegalArgumentException("Move must have the format A3-B4 or C3-E5-G7");
        }
        List<Position> path = new ArrayList<>();
        for (String part : parts) {
            path.add(Position.parse(part));
        }
        return new Move(path);
    }

    public Position getFrom() {
        return path.get(0);
    }

    public Position getTo() {
        return path.get(path.size() - 1);
    }

    public List<Position> getPath() {
        return path;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Move)) {
            return false;
        }
        return path.equals(((Move) o).path);
    }

    @Override
    public int hashCode() {
        return path.hashCode();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Position position : path) {
            if (sb.length() > 0) {
                sb.append("-");
            }
            sb.append(position);
        }
        return sb.toString();
    }
}