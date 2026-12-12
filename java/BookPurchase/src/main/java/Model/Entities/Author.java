package Model.Entities;

import Model.Exceptions.StringTooLongException;

import java.time.LocalDate;

public class Author extends Entity {
    public static final int lastNameMaxLength = 19;
    public static final int firstNameMaxLength = 19;
    public static final String dateFormat = "YYYY-MM-dd";

    private String lastName;
    private String firstName;
    private LocalDate birthDate;

    public Author(Integer id, String lastName, String firstName, LocalDate birthDate)
    {
        super(id);
        setLastName(lastName);
        setFirstName(firstName);
        setBirthDate(birthDate);
    }

    public String getLastName() {
        return lastName;
    }

    public String getFirstName()
    {
        return firstName;
    }

    public LocalDate getBirthDate()
    {
        return birthDate;
    }

    public void setLastName(String lastName) throws IllegalArgumentException
    {
        if(lastName == null) throw new IllegalArgumentException("Last name cannot be null");
        if (lastName.isBlank()) throw new IllegalArgumentException("Last name must not be blank");
        if (lastName.length() > lastNameMaxLength)
            throw new StringTooLongException(lastName.length(), lastNameMaxLength);

        this.lastName = lastName;
    }

    public void setFirstName(String firstName) throws IllegalArgumentException {
        if(firstName == null) throw new IllegalArgumentException("Field cannot be null");

        if (firstName.isBlank())
            throw new IllegalArgumentException("First name must not be blank");

        if (firstName.length() > firstNameMaxLength)
            throw new StringTooLongException(firstName.length(), firstNameMaxLength);

        this.firstName = firstName;
    }

    public void setBirthDate(LocalDate birthDate) throws IllegalArgumentException {
        if(birthDate == null || birthDate.isAfter(LocalDate.now())) throw new IllegalArgumentException("Birth date must be not null and a valid date");

        this.birthDate = birthDate;
    }
}
