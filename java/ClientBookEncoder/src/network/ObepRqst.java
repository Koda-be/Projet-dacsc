package network;

public class ObepRqst
{
    private Command command;
    private Status status;
    private ObepSerialisable[] arg;

    public ObepRqst(Command command, Status status, ObepSerialisable[] arg)
    {
        this.command = command;
        this.status = status;
        this.arg = arg;
    }

    public void deserialise(String str)
    {

    }

    public void setCommand(Command command) {
        this.command = command;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void setArg(ObepSerialisable[] arg) {
        this.arg = arg;
    }

    public Command getCommand() {
        return command;
    }

    public Status getStatus() {
        return status;
    }

    public ObepSerialisable[] getArg() {
        return arg;
    }
}

