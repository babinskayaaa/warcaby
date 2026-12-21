package pl.pwr.warcaby.rules;

import java.util.List;

import pl.pwr.warcaby.model.Position;

// Wynik sprawdzenia ruchu
public class MoveResult {
    private final boolean valid;
    private final String message;
    private final List<Position> captured;

    private MoveResult(boolean valid, String message, List<Position> captured) {
        this.valid = valid;
        this.message = message;
        this.captured = captured;
    }

    public static MoveResult ok() {
        return new MoveResult(true, "OK", List.of());
    }

    public static MoveResult capture(List<Position> captured) {
        return new MoveResult(true, "OK", List.copyOf(captured));
    }

    public static MoveResult invalid(String reason) {
        return new MoveResult(false, reason, List.of());
    }

    public boolean isValid() {
        return valid;
    }

    public String getMessage() {
        return message;
    }

    public List<Position> getCaptured() {
        return captured;
    }

    public boolean isCapture() {
        return !captured.isEmpty();
    }
}