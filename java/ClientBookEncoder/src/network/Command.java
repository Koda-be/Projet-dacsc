package network;

public enum Command {
    LOGIN, LOGOUT, GETAUTH, GETSUBJ, ADDAUTH, ADDSUBJ, ADDBOOK;

    public String wireName() {
        return name() + " ".repeat(7 - name().length());
    }
}
