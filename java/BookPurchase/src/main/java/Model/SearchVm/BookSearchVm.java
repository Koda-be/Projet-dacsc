package Model.SearchVm;

import java.util.ArrayList;

public class BookSearchVm extends ArrayListSearchVm {
    private Integer id;
    private AuthorSearchVm author;
    private SubjectSearchVm subject;
    private String title;
    private Float maxPrice;

    public BookSearchVm(Integer id, AuthorSearchVm author, SubjectSearchVm subject, String title, Float maxPrice) {
        this.id = id;
        this.author = author;
        this.subject = subject;
        this.title = title;
        this.maxPrice = maxPrice;
    }

    @Override
    protected void updateParameters() {
        super.updateParameters();

        if(id != null)
            parameters.add(String.valueOf(id));


        if(author != null) {
            if(author.getLastName() != null) parameters.add(author.getLastName());
            if(author.getFirstName() != null) parameters.add(author.getFirstName());
        }

        if(subject != null && subject.getName() != null)
            parameters.add(subject.getName()); {}

        if(title != null)
            parameters.add(title);

        if(maxPrice != null)
            parameters.add(maxPrice.toString());
    }

    @Override
    public String getTemplate(String dbName)
    {
        updateParameters();

        StringBuilder sb = new StringBuilder("WHERE ");

        if(id != null)
            sb.append("id = ? AND ");

        if(author != null){
            sb.insert(0, "INNER JOIN authors ON books.author_id = authors.id ");
            if(author.getLastName() != null) sb.append("authors.lastName like ? AND ");
            if(author.getFirstName() != null) sb.append("authors.firstName like ? AND ");
        }

        if(subject != null && subject.getName() != null){
            sb.insert(0, "INNER JOIN subjects ON books.subject_id = subjects.id ");
            sb.append("subject.name like ? AND ");
        }

        if(title != null){
            sb.append("title like ? AND ");
        }

        if(maxPrice != null){
            sb.append("price <= ? AND ");
        }

        sb.append("1=1 ");

        return sb.toString();
    }

    @Override
    public ArrayList<String> getParameters() {
        return parameters;
    }

    @Override
    public String toString() {
        return "id=" + id + ", author first name=" + author.getFirstName() + ", author last name=" + author.getLastName() + ", subject=" + subject + ", title=" + title  + ", maxPrice=" + maxPrice;
    }

    public static void main(String[] argc)
    {
        AuthorSearchVm asv = new AuthorSearchVm(null, "Hello", "World");
        SubjectSearchVm ssv = new SubjectSearchVm(null, "Science");
        BookSearchVm bsv = new BookSearchVm(2, asv, ssv, "Fourmi", 10.0F);

        System.out.println(bsv.getTemplate("books"));

        ArrayList<String> al = bsv.getParameters();

        for(int i = 0; i < al.size(); i++)
            System.out.print(al.get(i) + "\t");
    }
}
