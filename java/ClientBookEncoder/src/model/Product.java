package model;

public abstract class Product {
    private int ID;

    protected Product(int id)
    { ID = id; }

    protected String serialize()
    {
        return "ID:" + ID;
    }

    public void setID(Integer ID) {
        this.ID = ID;
    }

    public int getID()
    {
        return ID;
    }
}
