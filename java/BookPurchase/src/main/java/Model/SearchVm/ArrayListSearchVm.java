package Model.SearchVm;

import java.io.Serializable;
import java.util.ArrayList;

public abstract class ArrayListSearchVm implements SearchVm, Serializable {
    protected ArrayList<String> parameters;

    public ArrayListSearchVm() {
        this.parameters = new ArrayList<>();
    }

    protected void updateParameters()
    {
        parameters.clear();
    }
}
