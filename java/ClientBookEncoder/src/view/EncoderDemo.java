package view;

import model.Author;
import model.BookDraft;
import model.Subject;

import java.awt.EventQueue;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** In-memory sample data for checking the Swing view independently of OBEP. */
public final class EncoderDemo {
    private final EncoderWindow window = new EncoderWindow();
    private final List<Author> authors = new ArrayList<>(List.of(
            new Author(1, "Moreau", "Élise", "1980-04-12"),
            new Author(2, "Lambert", "Thomas", "1975-09-06")));
    private final List<Subject> subjects = new ArrayList<>(List.of(
            new Subject(1, "Informatique"), new Subject(2, "Sciences")));
    private final Set<String> bookIsbns = new HashSet<>();

    private EncoderDemo() {
        window.setAuthenticated(false, "Mode démo · Déconnecté");
        window.onLogin(() -> window.askLogin().ifPresent(this::login));
        window.onLogout(this::logout);
        window.onAddAuthor(() -> window.askAuthor().ifPresent(this::addAuthor));
        window.onAddSubject(() -> window.askSubject().ifPresent(this::addSubject));
        window.onAddBook(this::addBook);
    }

    public static void launch() {
        EventQueue.invokeLater(() -> new EncoderDemo().window.setVisible(true));
    }

    private void login(EncoderWindow.LoginInput input) {
        boolean accepted = !input.login().isEmpty() && input.password().length > 0;
        Arrays.fill(input.password(), '\0');
        if (!accepted) {
            window.showError("Saisissez un identifiant et un mot de passe fictifs pour la démonstration.");
            return;
        }
        window.setAuthors(authors);
        window.setSubjects(subjects);
        window.setAuthenticated(true, "Mode démo · Session ouverte");
    }

    private void logout() {
        window.setAuthenticated(false, "Mode démo · Déconnecté");
        window.setAuthors(List.of());
        window.setSubjects(List.of());
        window.clearBookForm();
        window.clearSessionBooks();
    }

    private void addAuthor(EncoderWindow.AuthorInput input) {
        boolean exists = authors.stream().anyMatch(author -> author.lastName().equalsIgnoreCase(input.lastName())
                && author.firstName().equalsIgnoreCase(input.firstName()));
        if (exists) {
            window.showError("Cet auteur existe déjà dans la démonstration.");
            return;
        }
        Author author = new Author(authors.size() + 1, input.lastName(), input.firstName(), input.birthDate().toString());
        authors.add(author);
        window.setAuthors(authors);
        window.selectAuthor(author);
        window.showConfirmation("Auteur ajouté · ID " + author.id());
    }

    private void addSubject(String name) {
        if (subjects.stream().anyMatch(subject -> subject.name().equalsIgnoreCase(name))) {
            window.showError("Ce sujet existe déjà dans la démonstration.");
            return;
        }
        Subject subject = new Subject(subjects.size() + 1, name);
        subjects.add(subject);
        window.setSubjects(subjects);
        window.selectSubject(subject);
        window.showConfirmation("Sujet ajouté · ID " + subject.id());
    }

    private void addBook() {
        BookDraft book;
        try {
            book = window.readBook();
        } catch (IllegalArgumentException e) {
            window.showError(e.getMessage());
            return;
        }
        if (!bookIsbns.add(book.isbn())) {
            window.showError("Cet ISBN existe déjà dans la démonstration.");
            return;
        }
        int id = bookIsbns.size();
        Author author = authors.get(book.authorId() - 1);
        Subject subject = subjects.get(book.subjectId() - 1);
        window.showAddedBook(id, book, author, subject);
        window.clearBookForm();
        window.showConfirmation("Livre ajouté · ID " + id);
    }
}
