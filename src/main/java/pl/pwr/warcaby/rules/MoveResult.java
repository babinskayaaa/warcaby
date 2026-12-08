package pl.pwr.warcaby.rules;

public class MoveResult {
    private final boolean valid;   // czy ruch jest poprawny
    private final String message;  // komunikat, np. powód błędu

    private MoveResult(boolean valid, String message) {
        this.valid = valid;
        this.message = message;
    }

    // ruch poprawny
    public static MoveResult ok() {
        return new MoveResult(true, "OK");
    }

    // ruch niepoprawny, z powodem
    public static MoveResult invalid(String reason) {
        return new MoveResult(false, reason);
    }

    public boolean isValid() {
        return valid;
    }

    public String getMessage() {
        return message;
    }
}