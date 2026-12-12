package Entities;

import java.io.Serializable;

public class Entity implements Serializable {
    private int ID;

    public Entity(int ID)
    {
        this.ID = ID;
    }

    public Entity()
    {
        this(0);
    }

    public int getID() {
        return ID;
    }

    public void setID(int ID) {
        this.ID = ID;
    }

    @Override
    public String toString() {
        return "ID: " + ID;
    }
}
