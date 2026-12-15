# Dokumentacja UML – Warcaby

## 1. Diagram sekwencji – wykonanie ruchu

Diagram pokazuje, co dzieje się po wpisaniu ruchu przez gracza i w jaki sposób serwer go obsługuje.

```mermaid
sequenceDiagram
    actor Gracz
    participant UI as ConsoleUI
    participant Handler as ClientHandler
    participant Protocol
    participant Session as GameSession
    participant State as SessionState
    participant Game

    Gracz->>UI: Wpisuje MOVE A3-B4
    UI->>Handler: Wysyła wiadomość przez socket
    Handler->>Protocol: readCommand()
    Protocol-->>Handler: MoveCommand
    Handler->>Session: handleMove(color, move)
    Session->>State: handleMove(game, player, move)
    State->>Game: makeMove(player, move)

    alt Ruch jest poprawny
        Game->>Game: Sprawdza i wykonuje ruch
        Game->>Session: onMoveMade(move, player)
        Session->>Handler: Wysyła MOVED i BOARD
        Session->>Session: Informuje o kolejności ruchów
        Game-->>State: MoveResult
        State-->>Session: MoveResult
    else Ruch jest niepoprawny
        Game-->>State: Niepoprawny MoveResult
        State-->>Session: Niepoprawny MoveResult
        Session->>Handler: Wysyła INVALID
    end
```

### Jak działa ten proces?

1. Gracz wpisuje ruch, np. `MOVE A3-B4`.
2. Polecenie trafia przez socket do serwera.
3. `ClientHandler` odczytuje wiadomość, a `Protocol` sprawdza jej format.
4. Jeśli polecenie jest poprawne, powstaje obiekt `MoveCommand`.
5. Następnie ruch trafia do `GameSession`.
6. Sesja przekazuje go do aktualnego stanu, a ten wywołuje metodę `Game.makeMove()`.
7. Klasa `Game` sprawdza, czy ruch jest dozwolony.
8. Jeśli wszystko jest poprawne, plansza zostaje zaktualizowana, a obaj gracze otrzymują nowe informacje.
9. Jeśli ruch jest błędny, gracz otrzymuje komunikat `INVALID`.

## 2. Diagram stanów – sesja gry

Poniższy diagram pokazuje, jakie stany może mieć sesja i kiedy następuje zmiana stanu.

```mermaid
stateDiagram-v2
    [*] --> WaitingForPlayers

    WaitingForPlayers --> WhiteTurn: Obaj gracze połączeni

    WhiteTurn --> BlackTurn: Poprawny ruch białych
    BlackTurn --> WhiteTurn: Poprawny ruch czarnych

    WhiteTurn --> Finished: Gracz się rozłączył
    BlackTurn --> Finished: Gracz się rozłączył

    Finished --> [*]
```

### Opis stanów

- **WaitingForPlayers** – oczekiwanie na rozpoczęcie gry.
- **WhiteTurn** – teraz ruch wykonuje biały gracz.
- **BlackTurn** – teraz ruch wykonuje czarny gracz.
- **Finished** – sesja jest zakończona.

Po poprawnym ruchu zmienia się kolej graczy. Jeśli ruch jest niepoprawny, kolejność pozostaje taka sama. Sesja kończy się również wtedy, gdy jeden z graczy się rozłączy.

## 3. Wzorce projektowe

W projekcie wykorzystaliśmy trzy wzorce projektowe: Observer, Command i State.

### Observer

Ten wzorzec służy do informowania sesji o wykonanym ruchu.

W naszym projekcie:
- `GameListener` jest interfejsem obserwatora.
- `GameSession` implementuje ten interfejs.
- Sesja rejestruje się w grze przez `game.addListener(this)`.
- Po poprawnym ruchu klasa `Game` wywołuje `onMoveMade()`.

Dzięki temu `Game` nie musi zajmować się wysyłaniem wiadomości do klientów. Robi to `GameSession`.

### Command

Command odpowiada za obsługę poleceń wysyłanych przez klienta.

W projekcie mamy:
- `Command` – wspólny interfejs.
- `MoveCommand` – polecenie wykonania ruchu.
- `QuitCommand` – polecenie zakończenia połączenia.
- `Protocol` – odczytuje wiadomość i tworzy odpowiedni obiekt.
- `ClientHandler` – sprawdza, jakie polecenie otrzymał, i odpowiednio na nie reaguje.

Dzięki temu różne polecenia są obsługiwane w uporządkowany sposób.

### State

State odpowiada za aktualny stan sesji gry.

W projekcie znajdują się:
- `SessionState` – interfejs stanów.
- `WaitingForPlayersState` – oczekiwanie na graczy.
- `WhiteTurnState` – tura białego gracza.
- `BlackTurnState` – tura czarnego gracza.
- `FinishedState` – zakończona sesja.

Aktualny stan jest przechowywany w `GameSession`. Kiedy gracz wykona poprawny ruch, stan zmienia się na odpowiadający kolejnemu graczowi. Sama klasa `Game` nadal sprawdza poprawność ruchów i kolejność tur.