# UML Documentation – Checkers

## 1. Sequence Diagram – Making a Move

The diagram shows what happens after a player enters a move and how the server processes it.

```mermaid
sequenceDiagram
    actor Player
    participant UI as ConsoleUI
    participant Handler as ClientHandler
    participant Protocol
    participant Session as GameSession
    participant State as SessionState
    participant Game

    Player->>UI: Enters MOVE A3-B4
    UI->>Handler: Sends message through socket
    Handler->>Protocol: readCommand()
    Protocol-->>Handler: MoveCommand
    Handler->>Session: handleMove(color, move)
    Session->>State: handleMove(game, player, move)
    State->>Game: makeMove(player, move)

    alt Valid move
        Game->>Game: Checks and executes move
        Game->>Session: onMoveMade(move, player)
        Session->>Handler: Sends MOVED and BOARD
        Session->>Session: Notifies both players about turns
        Game-->>State: MoveResult
        State-->>Session: MoveResult
    else Invalid move
        Game-->>State: Invalid MoveResult
        State-->>Session: Invalid MoveResult
        Session->>Handler: Sends INVALID
    end
```

### How does it work?

1. The player enters a move, for example `MOVE A3-B4`.
2. The command is sent to the server through a socket.
3. `ClientHandler` reads the message and `Protocol` checks its format.
4. If the command is correct, a `MoveCommand` object is created.
5. The move is then passed to `GameSession`.
6. The session passes it to the current state, which calls `Game.makeMove()`.
7. The `Game` class checks if the move is allowed.
8. If the move is valid, the board is updated and both players receive new information.
9. If the move is invalid, the player receives an `INVALID` message.

## 2. State Diagram – Game Session

The diagram shows the possible states of a game session and when the state changes.

```mermaid
stateDiagram-v2
    [*] --> WaitingForPlayers

    WaitingForPlayers --> WhiteTurn: Both players connected

    WhiteTurn --> BlackTurn: Valid move by WHITE
    BlackTurn --> WhiteTurn: Valid move by BLACK

    WhiteTurn --> Finished: Player disconnected
    BlackTurn --> Finished: Player disconnected

    Finished --> [*]
```

### State Description

- **WaitingForPlayers** – waiting for players to start the game.
- **WhiteTurn** – it is the white player's turn.
- **BlackTurn** – it is the black player's turn.
- **Finished** – the session has ended.

After a valid move, the turn changes to the other player. An invalid move does not change the turn. The session also ends if one of the players disconnects.

## 3. Design Patterns

We used three design patterns in the project: Observer, Command and State.

### Observer

This pattern is used to notify the game session when a move has been made.

In our project:
- `GameListener` is the observer interface.
- `GameSession` implements this interface.
- The session registers itself using `game.addListener(this)`.
- After a valid move, `Game` calls `onMoveMade()`.

This way, `Game` does not need to handle messages sent to clients. This is the responsibility of `GameSession`.

### Command

Command is used to handle commands sent by the client.

In our project:
- `Command` – the common interface.
- `MoveCommand` – represents a move request.
- `QuitCommand` – represents a request to disconnect.
- `Protocol` – reads the message and creates the correct object.
- `ClientHandler` – checks which command was received and handles it.

This keeps different commands organized and makes them easier to handle.

### State

State is used to represent the current state of the game session.

The project contains:
- `SessionState` – the state interface.
- `WaitingForPlayersState` – waiting for players.
- `WhiteTurnState` – the white player's turn.
- `BlackTurnState` – the black player's turn.
- `FinishedState` – the session has ended.

The current state is stored in `GameSession`. When a player makes a valid move, the state changes to the one corresponding to the next player. The `Game` class is still responsible for checking whether moves and turns are valid.