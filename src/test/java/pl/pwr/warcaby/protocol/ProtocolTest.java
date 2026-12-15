package pl.pwr.warcaby.protocol;

import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;


public class ProtocolTest {

    @Test
    public void shouldParseMoveCommand() {
        Command command = Protocol.parse("MOVE A3-B4");

        assertNotNull(command);  //sprawdza, czy polecenie nie jest równe null
        assertInstanceOf(MoveCommand.class, command);   //weryfikuje, czy polecenie jest obiektem MoveCommand

        MoveCommand move = (MoveCommand) command;

        //sprawdza poprawność współrzędnych
        assertEquals("A3", move.getFrom());
        assertEquals("B4", move.getTo());
    }

    @Test
    public void shouldParseQuitCommand() {
        Command command = Protocol.parse("QUIT");

        assertNotNull(command);
        assertInstanceOf(QuitCommand.class, command);
    }

    @Test
    public void shouldRejectInvalidCoordinates() {
        assertNull(Protocol.parse("MOVE A9-B4"));
        assertNull(Protocol.parse("MOVE Z3-B4"));
        assertNull(Protocol.parse("MOVE A3B4"));
    }

    @Test
    public void shouldRejectMoveWithoutCoordinates() {
        Command command = Protocol.parse("MOVE A3");

        assertNull(command);
    }

    @Test
    public void shouldRejectUnknownCommand() {
        Command command = Protocol.parse("HELLO A3-B4");

        assertNull(command);
    }

    @Test
    public void shouldRejectEmptyCommand() {
        assertNull(Protocol.parse(""));
        assertNull(Protocol.parse("   "));
    }

    @Test
    public void testReadCommands() throws IOException, InvalidCommandException {
        BufferedReader reader = new BufferedReader(
                new StringReader("MOVE A3-B4\nQUIT\n")
        );

        //pierwsze polecenie to rzeczywiście MoveCommand?
        //oczekiwano obiektu typu MoveCommand
        assertInstanceOf(MoveCommand.class,
                Protocol.readCommand(reader));  //odczytuje jeden wiersz i przekształca go w obiekt polecenia

        assertInstanceOf(QuitCommand.class,
                Protocol.readCommand(reader));

        //Czy program poprawnie określa koniec strumienia wejściowego?
        assertNull(Protocol.readCommand(reader));
    }



    @Test
    public void shouldThrowExceptionForInvalidCommand() {
        BufferedReader reader = new BufferedReader(
                new StringReader("HELLO\n")
        );

        // Sprawdzamy, czy metoda readCommand() rzuca wyjątek InvalidCommandException
        // w przypadku podania nieprawidłowej komendy
        assertThrows(
                InvalidCommandException.class,
                () -> Protocol.readCommand(reader)
        );
    }

}



//mvn test-compile
//mvn test -Dtest=ProtocolTest
