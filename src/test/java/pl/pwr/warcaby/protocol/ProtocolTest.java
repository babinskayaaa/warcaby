package pl.pwr.warcaby.protocol;

import org.junit.jupiter.api.Test;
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
        Command command = Protocol.parse("");

        assertNull(command);
    }
}

//mvn test-compile
//mvn test -Dtest=ProtocolTest
