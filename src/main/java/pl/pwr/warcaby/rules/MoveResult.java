package pl.pwr.warcaby.rules;

import pl.pwr.warcaby.model.Position;

public class MoveResult {
    private final boolean valid;// czy ruch jest poprawny
    private final String message;// komunikat, np. powód błędu
    private final Position captured;// zbity pion (null = nie było bicia)

    private MoveResult(boolean valid, String message, Position captured) {
        this.valid = valid;
        this.message = message;
        this.captured = captured;
    }

    // zwykły poprawny ruch
    public static MoveResult ok() {
        return new MoveResult(true, "OK", null);
    }

    // poprawne bicie – zapamiętujemy, który pion zbito
    public static MoveResult capture(Position captured) {
        return new MoveResult(true, "OK", captured);
    }

    // ruch niepoprawny, z powodem
    public static MoveResult invalid(String reason) {
        return new MoveResult(false, reason, null);
    }

    public boolean isValid() {
        return valid;
    }

    public String getMessage() {
        return message;
    }

    public Position getCaptured() {
        return captured;
    }

    public boolean isCapture() {
        return captured != null;
    }
}