package pl.pwr.warcaby.protocol;

public class MoveCommand implements Command{
    private final String from;
    private final String to;

    public MoveCommand(String from, String to){
        this.from = from;
        this.to = to;
    }

    public String getFrom(){
        return from;
    }

    public String getTo(){
        return to;
    }
}
