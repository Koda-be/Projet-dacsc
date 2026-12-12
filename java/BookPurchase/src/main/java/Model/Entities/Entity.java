package Model.Entities;

import java.io.Serializable;

public class Entity implements Serializable {
    private Integer id;

    public Entity(Integer id)
    {
        this.id = id;
    }

    public Entity()
    {
        this(0);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "ID: " + id;
    }
}
