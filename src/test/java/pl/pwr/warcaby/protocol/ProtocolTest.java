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
}

//mvn test-compile
//mvn test -Dtest=ProtocolTest
