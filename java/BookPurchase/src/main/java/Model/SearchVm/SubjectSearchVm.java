package Model.SearchVm;

import java.util.ArrayList;

public class SubjectSearchVm extends ArrayListSearchVm {
    private Integer id;
    private String name;

    public SubjectSearchVm(Integer id, String name) {
        super();
        this.id = id;
        this.name = name;
        updateParameters();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
        updateParameters();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        updateParameters();
    }

    @Override
    protected void updateParameters() {
        super.updateParameters();

        if(id != null) {
            parameters.add(String.valueOf(id));
        }

        if(name != null) {
            parameters.add(name);
        }
    }

    @Override
    public String getTemplate(String dbName)
    {
        updateParameters();

        StringBuilder sb = new StringBuilder("WHERE ");
        if(id != null) {
            sb.append("id = ? AND ");
        }

        if(name != null) {
            sb.append("name like ? AND ");
        }

        sb.append("1=1");

        return sb.toString();
    }

    @Override
    public ArrayList<String> getParameters() {
        return parameters;
    }

    @Override
    public String toString() {
        return "id=" + id + ", name=" + name;
    }
}
