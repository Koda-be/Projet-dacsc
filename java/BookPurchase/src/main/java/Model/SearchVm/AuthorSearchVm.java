package Model.SearchVm;

import java.util.ArrayList;

public class AuthorSearchVm extends ArrayListSearchVm {
    private Integer id;
    private String lastName;
    private String firstName;


    public AuthorSearchVm(Integer id, String lastName, String firstName) {
        super();
        this.id = id;
        this.lastName = lastName;
        this.firstName = firstName;
        updateParameters();
    }

    public AuthorSearchVm() {
        this(null, null, null);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
        updateParameters();
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
        updateParameters();
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
        updateParameters();
    }

    @Override
    protected void updateParameters() {
        super.updateParameters();
        if(id != null) {
            parameters.add(String.valueOf(id));
        }

        if(lastName != null) {
            parameters.add(lastName);
        }

        if(firstName != null) {
            parameters.add(firstName);
        }
    }

    @Override
    public String getTemplate(String dbName)
    {
        updateParameters();

        StringBuilder sb = new StringBuilder("WHERE ");

        if(id != null) {
            sb.append("id=? AND ");
        }

        if(lastName != null) {
            sb.append("lastName like ? AND ");
        }

        if(firstName != null) {
            sb.append("firstName like ? AND ");
        }

        sb.append("1=1");

        return sb.toString();
    }

    @Override
    public ArrayList<String> getParameters(){
        return parameters;
    }

    public String toString() {
        return "id: " + id + ", first name: " + firstName + ", last name: " + lastName;
    }
}

