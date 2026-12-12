package Model.Exceptions;

public class StringTooLongException extends IllegalArgumentException {
    private int attemptedSize;
    private int maxSize;

    public StringTooLongException(String message, int attemptedSize, int maxSize) throws IllegalArgumentException{
        super(message);

        if(maxSize >= attemptedSize) throw new IllegalArgumentException("Max size has to be lower than attempted size");

        this.attemptedSize = attemptedSize;
        this.maxSize = maxSize;
    }

    public StringTooLongException(int attemptedSize, int maxSize)
    { this("Attempted size is longer than maximum expected size", attemptedSize, maxSize); }

    @Override
    public String toString() {
        return super.toString() + ": attempted size=" + attemptedSize + ", max size=" + maxSize;
    }

    public int getAttemptedSize() {
        return attemptedSize;
    }

    public int getMaxSize()
    {
        return maxSize;
    }

}
