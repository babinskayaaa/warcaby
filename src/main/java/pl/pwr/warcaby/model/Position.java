package pl.pwr.warcaby.model;

public class Position {
    private final int col; // kolumna: A=0, B=1, ... H=7
    private final int row; // rząd:    1=0, 2=1, ... 8=7

    public Position(int col, int row) {
        if (col < 0 || col > 7 || row < 0 || row > 7) {
            throw new IllegalArgumentException("Field outside the board");
        }
        this.col = col;
        this.row = row;
    }

    public static Position parse(String text) {
        text = text.trim().toUpperCase();
        if (text.length() != 2) {
            throw new IllegalArgumentException("Invalid field: " + text);
        }
        int col = text.charAt(0) - 'A';
        int row = text.charAt(1) - '1';
        return new Position(col, row);
    }

    public int getCol() {
        return col;
    }

    public int getRow() {
        return row;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Position)) {
            return false;
        }
        Position other = (Position) o;
        return col == other.col && row == other.row;
    }

    @Override
    public int hashCode() {
        return col * 8 + row;
    }

    @Override
    public String toString() {
        return "" + (char) ('A' + col) + (row + 1);
    }
}