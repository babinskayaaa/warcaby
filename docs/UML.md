# Dokumentacja UML – Warcaby (część sieciowa)
 
Diagram klas części logicznej (model, zasady, gra, widok) znajduje się w pliku
[`class-diagram.png`](class-diagram.png).
 
## 1. Diagram klas – część sieciowa
 
Diagram pokazuje klasy serwera, klienta i protokołu oraz ich połączenie z logiką gry.
Klasy z części logicznej (`Game`, `GameListener`, `MoveResult`, `BoardFormatter`) są pokazane
bez szczegółów – ich pola i metody są na diagramie klas części logicznej.
 
```mermaid
classDiagram
direction TB
 
namespace server {
class Server {
-port : int
+start()
+main(args : String[])$
}
class ClientHandler {
-socket : Socket
-color : Color
-writer : PrintWriter
-gameSession : GameSession
+sendMessage(message : String)
+setGameSession(gameSession : GameSession)
+run()
}
class GameSession {
-game : Game
-whitePlayer : ClientHandler
-blackPlayer : ClientHandler
-state : SessionState
+startGame()
+playerReady(player : Color)
+handleMove(player : Color, move : Move)
+onMoveMade(move : Move, player : Color)
+playerDisconnected(player : Color)
-serializeBoard() String
}
}
 
namespace state {
class SessionState {
<<interface>>
+handleMove(game : Game, player : Color, move : Move) MoveResult
}
class WaitingForPlayersState {
+handleMove(game : Game, player : Color, move : Move) MoveResult
}
class WhiteTurnState {
+handleMove(game : Game, player : Color, move : Move) MoveResult
}
class BlackTurnState {
+handleMove(game : Game, player : Color, move : Move) MoveResult
}
class FinishedState {
+handleMove(game : Game, player : Color, move : Move) MoveResult
}
}
 
namespace protocol {
class Protocol {
+readCommand(reader : BufferedReader)$ Command
+parse(line : String)$ Command
}
class Command {
<<interface>>
}
class MoveCommand {
-from : String
-to : String
+getFrom() String
+getTo() String
}
class QuitCommand
class InvalidCommandException {
<<exception>>
}
}
 
namespace client {
class Client {
-host : String
+start()
+main(args : String[])$
}
class ConsoleUI {
+start(writer : PrintWriter)
+displayMessage(message : String)
-displayBoard(text : String)
}
class ServerMessageListener {
-reader : BufferedReader
-consoleUI : ConsoleUI
+run()
}
}
 
namespace logika {
class Game
class GameListener {
<<interface>>
}
class MoveResult
class BoardFormatter
}
 
class Runnable {
<<interface>>
}
 
Server ..> ClientHandler : tworzy
Server ..> GameSession : tworzy
Server ..> Game : tworzy
ClientHandler ..|> Runnable
ClientHandler --> "0..1" GameSession : przekazuje ruchy
ClientHandler ..> Protocol : odczytuje komendy
GameSession ..|> GameListener
GameSession "1" --> "1" Game : wykonuje ruchy
GameSession "1" --> "2" ClientHandler : wysyła wiadomości
GameSession "1" --> "1" SessionState : aktualny stan
WaitingForPlayersState ..|> SessionState
WhiteTurnState ..|> SessionState
BlackTurnState ..|> SessionState
FinishedState ..|> SessionState
SessionState ..> MoveResult : zwraca
Protocol ..> Command : tworzy
Protocol ..> InvalidCommandException : rzuca
MoveCommand ..|> Command
QuitCommand ..|> Command
Client ..> ConsoleUI : tworzy
Client ..> ServerMessageListener : tworzy
ServerMessageListener ..|> Runnable
ServerMessageListener --> "1" ConsoleUI : przekazuje wiadomości
ConsoleUI ..> BoardFormatter : wyświetla planszę
```
 
## 2. Diagram sekwencji – wykonanie ruchu
 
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
 
Gracz->>UI: Wpisuje A3-B4
UI->>Handler: MOVE A3-B4 (przez socket)
Handler->>Protocol: readCommand()
Protocol-->>Handler: MoveCommand
Handler->>Session: handleMove(color, move)
Session->>State: handleMove(game, player, move)
State->>Game: makeMove(player, move)
 
alt Ruch jest poprawny
Game->>Game: Sprawdza i wykonuje ruch
Game->>Session: onMoveMade(move, player)
Session->>Handler: Wysyła MOVED i BOARD do obu graczy
Session->>Handler: Wysyła YOUR_TURN / OPPONENT_TURN
Game-->>State: MoveResult
State-->>Session: MoveResult
Session->>Session: Zmienia stan na turę przeciwnika
Handler-->>UI: MOVED, BOARD, YOUR_TURN / OPPONENT_TURN
UI-->>Gracz: Wyświetla planszę
else Ruch jest niepoprawny
Game-->>State: Niepoprawny MoveResult
State-->>Session: Niepoprawny MoveResult
Session->>Handler: Wysyła INVALID tylko do tego gracza
Handler-->>UI: INVALID
UI-->>Gracz: Wyświetla błąd
end
```
 
### Jak działa ten proces?
 
1. Gracz wpisuje ruch, np. `A3-B4`. `ConsoleUI` sprawdza format i wysyła do serwera `MOVE A3-B4`.
2. Polecenie trafia przez socket do serwera.
3. `ClientHandler` odczytuje wiadomość, a `Protocol` sprawdza jej format.
4. Jeśli polecenie jest poprawne, powstaje obiekt `MoveCommand`, z którego tworzony jest `Move`.
5. Następnie ruch trafia do `GameSession`.
6. Sesja przekazuje go do aktualnego stanu, a ten wywołuje metodę `Game.makeMove()`.
7. Klasa `Game` sprawdza, czy ruch jest dozwolony.
8. Jeśli ruch jest poprawny, plansza zostaje zaktualizowana, obaj gracze dostają `MOVED` i `BOARD`,
   a sesja przechodzi do stanu tury przeciwnika.
9. Jeśli ruch jest błędny, komunikat `INVALID` dostaje tylko gracz, który wykonał ruch.
    
## 3. Diagram stanów – sesja gry
 
Poniższy diagram pokazuje, jakie stany może mieć sesja i kiedy następuje zmiana stanu.
 
```mermaid
stateDiagram-v2
[*] --> WaitingForPlayers
 
WaitingForPlayers --> WhiteTurn: Obaj gracze połączeni
 
WhiteTurn --> BlackTurn: Poprawny ruch białych
BlackTurn --> WhiteTurn: Poprawny ruch czarnych
 
WhiteTurn --> WhiteTurn: Niepoprawny ruch
BlackTurn --> BlackTurn: Niepoprawny ruch
 
WhiteTurn --> Finished: Gracz się rozłączył lub QUIT
BlackTurn --> Finished: Gracz się rozłączył lub QUIT
 
Finished --> [*]
```
 
### Opis stanów
 
- **WaitingForPlayers** – oczekiwanie na rozpoczęcie gry.
- **WhiteTurn** – teraz ruch wykonuje biały gracz.
- **BlackTurn** – teraz ruch wykonuje czarny gracz.
- **Finished** – sesja jest zakończona.
   
  Po poprawnym ruchu zmienia się kolej graczy. Jeśli ruch jest niepoprawny, kolejność pozostaje taka sama.
  Sesja kończy się, gdy jeden z graczy się rozłączy lub wpisze `QUIT`.
   
## 4. Wzorce projektowe
 
W części sieciowej wykorzystaliśmy trzy wzorce: Observer, Command i State.
Pozostałe wzorce (Strategy, Facade, Factory Method) są opisane w `README.md`.
 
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
   
  Aktualny stan jest przechowywany w `GameSession`. Kiedy gracz wykona poprawny ruch, stan zmienia się
  na odpowiadający kolejnemu graczowi. Sama klasa `Game` nadal sprawdza poprawność ruchów i kolejność tur.