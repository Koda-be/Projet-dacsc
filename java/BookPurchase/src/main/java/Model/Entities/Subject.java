package Model.Entities;

import Model.Exceptions.StringTooLongException;

public class Subject extends Entity{
    public static final int nameMaxLength = 19;

    private String name;

    public Subject(Integer id, String name) throws StringTooLongException
    {
        setId(id);
        setName(name);
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name) throws StringTooLongException
    {
        if(name.length() > nameMaxLength) throw new StringTooLongException(name.length(), nameMaxLength);
        this.name = name;
    }

    @Override
    public String toString() {
        return super.toString() + ", name = " + name;
    }
}
