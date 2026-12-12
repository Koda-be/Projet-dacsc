package model;

import java.security.InvalidParameterException;

public class StringTooLongException extends IllegalArgumentException {
    private int maxLength;
    public StringTooLongException(String message, int maxLength) {
        super(message);
        this.maxLength = maxLength;
    }

    public int getMaxLength() {
        return maxLength;
    }

    public
}
