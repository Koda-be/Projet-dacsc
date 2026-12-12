package Model.Entities;

import Model.Exceptions.StringTooLongException;

public class Book extends Entity
{
    public static final int titleMaxLength = 99;
    public static final int isbnMaxLength = 19;

    private Author auth;
    private Subject subj;
    private int pageCount;
    private int stock;
    private float price;
    private int publishYear;
    private String title;
    private String isbn;

    public Book(int id, Author author, Subject subject, int pageCount, int stock, float price, int publishYear, String title, String isbn)
    {
        super(id);
    }

    public Book()
    {
        this(0, null, null, 0, 0, 0, 1970, null, null);
    }

    public Author getAuth() {
        return auth;
    }

    public Subject getSubject() {
        return subj;
    }

    public int getPageCount() {
        return pageCount;
    }

    public int getStock() {
        return stock;
    }

    public float getPrice() {
        return price;
    }

    public int getPublishYear() {
        return publishYear;
    }

    public String getTitle() {
        return title;
    }

    public String getIsbn() {
        return isbn;
    }


    public void setAuth(Author auth) {
        if(auth == null) throw new IllegalArgumentException("Author cannot be null");
        this.auth = auth;
    }

    public void setSubject(Subject subj) {
        if(subj == null) throw new IllegalArgumentException("Subject cannot be null");
        this.subj = subj;
    }

    public void setPageCount(int pageCount) throws IllegalArgumentException {
        if(pageCount < 0) throw new IllegalArgumentException("Page count cannot be negative");
        this.pageCount = pageCount;
    }

    public void setStock(int stock) {
        if(stock < 0) throw new IllegalArgumentException("Stock cannot be negative");
        this.stock = stock;
    }

    public void setPrice(float price) {
        if(price < 0) throw new IllegalArgumentException("Price cannot be negative");
        this.price = price;
    }

    public void setPublishYear(int publishYear) {
        this.publishYear = publishYear;
    }

    public void setTitle(String title) {
        if(title == null) throw new IllegalArgumentException("Title cannot be null");
        if(title.length() > titleMaxLength) throw new StringTooLongException(title.length(), titleMaxLength);
        this.title = title;
    }

    public void setIsbn(String isbn) throws IllegalArgumentException {
        if(isbn == null) throw new IllegalArgumentException("ISBN cannot be null");
        if(isbn.length() > isbnMaxLength) throw new StringTooLongException(isbn.length(), isbnMaxLength);
        this.isbn = isbn;
    }

    @Override
    public String toString() {
        return super.toString()
                + ", author ID: " + auth.getId()
                + ", subject ID: " + subj.getId()
                + ", page count: " + pageCount
                + ", stock: " + stock
                + ", price: " + price
                + ", publish year: " + publishYear
                + ", title: " + title
                + ", isbn: " + isbn;
    }
}
