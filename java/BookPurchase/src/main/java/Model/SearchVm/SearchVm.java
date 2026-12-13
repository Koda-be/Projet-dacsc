package Model.SearchVm;

import java.util.ArrayList;

public interface SearchVm {
    public String getTemplate(String dbName);
    public ArrayList<String> getParameters();
}
