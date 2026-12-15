
package pl.pwr.warcaby.client;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.StringReader;

import static org.mockito.Mockito.*;

public class ServerMessageListenerTest {

    @Test
    public void shouldForwardServerMessagesToConsoleUI() {
        BufferedReader reader = new BufferedReader(
                new StringReader(
                        "WELCOME WHITE\n" +
                                "YOUR_TURN\n" +
                                "MOVED WHITE A3-B4\n"
                )
        );

        ConsoleUI consoleUI = mock(ConsoleUI.class);

        ServerMessageListener listener =
                new ServerMessageListener(reader, consoleUI);

        listener.run();

        verify(consoleUI).displayMessage("WELCOME WHITE");
        verify(consoleUI).displayMessage("YOUR_TURN");
        verify(consoleUI).displayMessage("MOVED WHITE A3-B4");
    }


    @Test
    public void shouldNotifyConsoleUIWhenServerDisconnects() {
        BufferedReader reader = new BufferedReader(
                new StringReader("")
        );

        ConsoleUI consoleUI = mock(ConsoleUI.class);

        ServerMessageListener listener =
                new ServerMessageListener(reader, consoleUI);

        listener.run();

        verify(consoleUI).displayMessage("SERVER_DISCONNECTED");
    }


}
