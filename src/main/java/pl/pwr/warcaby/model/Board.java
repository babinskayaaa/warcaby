package pl.pwr.warcaby.model;

// Plansza 8x8
public class Board {
    private final Field[][] fields = new Field[8][8];

    // tworzy pustą planszę: 64 pola bez pionów
    public Board() {
        for (int col = 0; col < 8; col++) {
            for (int row = 0; row < 8; row++) {
                fields[col][row] = new Field(new Position(col, row));
            }
        }
    }

    // tworzy planszę z ustawieniem początkowym:
    // białe w rzędach 1-3, czarne w rzędach 6-8, tylko na ciemnych polach po 12 pionów
    public static Board createInitial() {
        Board board = new Board();
        for (int col = 0; col < 8; col++) {
            for (int row = 0; row < 8; row++) {
                Field field = board.fields[col][row];
                if (!field.isDark()) {
                    continue;
                }
                if (row <= 2) {
                    field.setPiece(new Piece(Color.WHITE));
                } else if (row >= 5) {
                    field.setPiece(new Piece(Color.BLACK));
                }
            }
        }
        return board;
    }

    public Field getField(Position pos) {
        return fields[pos.getCol()][pos.getRow()];
    }

    public Piece getPiece(Position pos) {
        return getField(pos).getPiece();
    }

    public boolean isEmpty(Position pos) {
        return getField(pos).isEmpty();
    }

    public void placePiece(Position pos, Piece piece) {
        getField(pos).setPiece(piece);
    }

    public void removePiece(Position pos) {
        getField(pos).setPiece(null);
    }

    public void movePiece(Position from, Position to) {
        Piece piece = getPiece(from);
        removePiece(from);
        placePiece(to, piece);
    }

    // ile pionów danego koloru jest na planszy
    public int countPieces(Color color) {
        int count = 0;
        for (int col = 0; col < 8; col++) {
            for (int row = 0; row < 8; row++) {
                Piece piece = fields[col][row].getPiece();
                if (piece != null && piece.getColor() == color) {
                    count++;
                }
            }
        }
        return count;
    }
    // stan planszy jako tekst, np. do wykrywania powtórzeń: w/b – piony, W/B – damki
    public String snapshot() {
        StringBuilder sb = new StringBuilder();
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = fields[col][row].getPiece();
                if (piece == null) {
                    sb.append('.');
                } else {
                    char letter = piece.getColor() == Color.WHITE ? 'w' : 'b';
                    sb.append(piece.isKing() ? Character.toUpperCase(letter) : letter);
                }
            }
        }
        return sb.toString();
    }
}