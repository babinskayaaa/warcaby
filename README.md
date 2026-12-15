# Warcaby – Technologie programowania 2026
 
System do gry w warcaby klasyczne (plansza 8x8) w architekturze klient–serwer.
Gracze łączą się z serwerem przez gniazda (sockets), wpisują ruchy w konsoli,
a serwer sprawdza ich poprawność i rozsyła wynik do obu graczy.
 
**Iteracja 1** – zaimplementowane zasady 1–4:
1. plansza 8x8, gra tylko na ciemnych polach,
2. po 12 pionów, zaczynają białe, ruchy na przemian,
3. pion porusza się po przekątnej do przodu o jedno pole,
4. pojedyncze bicie (do przodu i do tyłu), zbity pion znika z planszy.
 
Bez bicia wielokrotnego, przymusu bicia i damek – to kolejne iteracje.
 
## Wymagania
- Java 17+
- Maven 3.8+
 
## Budowanie i testy
```
mvn compile
mvn test
```
 
## Uruchomienie na jednym komputerze
Potrzebne są trzy terminale w katalogu projektu (po wcześniejszym `mvn compile`).
 
Terminal 1 – serwer:
```
java -cp target/classes pl.pwr.warcaby.server.Server
```
 
Terminal 2 – pierwszy gracz (białe):
```
java -cp target/classes pl.pwr.warcaby.client.Client
```
 
Terminal 3 – drugi gracz (czarne):
```
java -cp target/classes pl.pwr.warcaby.client.Client
```
 
Pierwszy podłączony gracz gra białymi, drugi – czarnymi.
 
## Uruchomienie na dwóch komputerach
1. Oba komputery muszą być w tej samej sieci (np. ten sam Wi-Fi lub hotspot z telefonu).
2. Na komputerze z serwerem sprawdź jego adres IP: Windows – `ipconfig` (IPv4 Address), Linux – `hostname -I`.
3. Uruchom serwer:
   ```
   java -cp target/classes pl.pwr.warcaby.server.Server
   ```
   Jeśli Windows zapyta o zaporę (firewall), zezwól na dostęp.
4. Na każdym komputerze uruchom klienta, podając adres IP serwera:
   ```
   java -cp target/classes pl.pwr.warcaby.client.Client 192.168.1.15
   ```
   Bez adresu klient łączy się z `localhost`.
 
Serwer działa na porcie 5000. Serwer najlepiej uruchamiać na zwykłym Windowsie/Linuksie,
a nie w WSL – do serwera w WSL inne komputery domyślnie nie mają dostępu.
 
## Jak grać
- Ruch wpisuje się w formacie `POLE-POLE`, np. `C3-D4` (wielkość liter nie ma znaczenia).
- Bicie to skok o dwa pola po przekątnej nad pionem przeciwnika, np. `D4-F6`.
- `QUIT` – wyjście z gry.
- Białe (`w`) stoją na dole (rzędy 1–3), czarne (`b`) na górze (rzędy 6–8), `.` – puste pole.
 
Przykład planszy:
```
   A  B  C  D  E  F  G  H
8  .  b  .  b  .  b  .  b  8
7  b  .  b  .  b  .  b  .  7
6  .  b  .  b  .  b  .  b  6
5  .  .  .  .  .  .  .  .  5
4  .  .  .  .  .  .  .  .  4
3  w  .  w  .  w  .  w  .  3
2  .  w  .  w  .  w  .  w  2
1  w  .  w  .  w  .  w  .  1
   A  B  C  D  E  F  G  H
```
 
Niepoprawny ruch (nie twoja tura, cudzy pion, ruch do tyłu, zajęte pole) jest odrzucany
przez serwer, a komunikat o błędzie dostaje tylko gracz, który go wykonał.
 
## Architektura
| Pakiet | Zawartość |
|---|---|
| `model` | `Board`, `Field`, `Piece`, `Position`, `Move`, `Color` – stan gry |
| `rules` | `MoveValidator`, `BasicRules`, `MoveResult` – sprawdzanie ruchów |
| `game` | `Game`, `GameListener` – przebieg gry i tury |
| `view` | `BoardFormatter` – wyświetlanie planszy w konsoli |
| `protocol` | `Protocol`, `Command`, `MoveCommand`, `QuitCommand` – komendy tekstowe |
| `server` | `Server`, `ClientHandler`, `GameSession`, `state` – serwer i sesja gry |
| `client` | `Client`, `ConsoleUI`, `ServerMessageListener` – aplikacja gracza |
 
Logika sprawdzania ruchów jest tylko po stronie serwera.
 
### Wzorce projektowe
- **Strategy** – `MoveValidator` / `BasicRules`: zasady można podmienić bez zmiany planszy i gry.
- **Facade** – `Game`: jeden punkt wejścia do logiki gry (tura, walidacja, wykonanie ruchu).
- **Observer** – `GameListener` / `GameSession`: sesja dostaje powiadomienie o wykonanym ruchu.
- **Factory Method** – `Board.createInitial()`, `Move.parse()`, `MoveResult.ok()/invalid()/capture()`.
- **Command** – `MoveCommand`, `QuitCommand`: komendy od klienta jako obiekty.
- **State** – `SessionState` i jego stany: tura białych, tura czarnych, koniec sesji.
 
## Dokumentacja UML
- Diagram klas: [`docs/class-diagram.png`](docs/class-diagram.png) (źródło: `docs/class-diagram.mmd`)
- Diagram klas części sieciowej, diagram sekwencji i diagram stanów: [`docs/UML.md`](docs/UML.md)
## Autorzy
- **Palina Babinskaya** – logika gry: model, zasady, `Game`, wyświetlanie planszy, testy, diagram klas
- **Maryia Samtsevich** – komunikacja sieciowa: protokół, serwer, klient, testy, diagram sekwencji i stanów
 