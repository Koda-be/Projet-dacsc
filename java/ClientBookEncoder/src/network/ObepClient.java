package network;

import model.Author;
import model.BookDraft;
import model.Subject;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.ProtocolException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static network.ObepFrame.Command.*;

/** Typed OBEP operations on one authenticated TCP session. */
public final class ObepClient implements AutoCloseable {
    private static final int SHORT_TEXT_LIMIT = 19;
    private static final int TITLE_LIMIT = 99;
    private static final BigDecimal MAX_PRICE = new BigDecimal(Float.toString(Float.MAX_VALUE));

    private final ObepConnection connection;

    public ObepClient(String host, int port, int connectTimeoutMillis, int readTimeoutMillis) throws IOException {
        connection = new ObepConnection(host, port, connectTimeoutMillis, readTimeoutMillis);
    }

    public boolean login(String login, String password) throws IOException {
        validateText(login, "Le login", SHORT_TEXT_LIMIT);
        validateText(password, "Le mot de passe", SHORT_TEXT_LIMIT);
        return exchangeWithoutResponseBody(LOGIN, "ID:0|login:" + login + "|password:" + password);
    }

    public boolean logout() throws IOException {
        return exchangeWithoutResponseBody(LOGOUT, "");
    }

    public List<Author> getAuthors() throws IOException, ObepRejectedException {
        List<Author> authors = new ArrayList<>();
        for (String entry : entries(requireSuccess(GETAUTH, ""))) {
            String[] fields = fieldsOf(entry, 4);
            authors.add(new Author(readId(value(fields[0], "ID")), value(fields[1], "lastname"),
                    value(fields[2], "firstname"), value(fields[3], "birthdate")));
        }
        return List.copyOf(authors);
    }

    public List<Subject> getSubjects() throws IOException, ObepRejectedException {
        List<Subject> subjects = new ArrayList<>();
        for (String entry : entries(requireSuccess(GETSUBJ, ""))) {
            String[] fields = fieldsOf(entry, 2);
            subjects.add(new Subject(readId(value(fields[0], "ID")), value(fields[1], "name")));
        }
        return List.copyOf(subjects);
    }

    public int addAuthor(String lastName, String firstName, LocalDate birthDate)
            throws IOException, ObepRejectedException {
        validateListText(lastName, "Le nom");
        validateListText(firstName, "Le prénom");
        String date = Objects.requireNonNull(birthDate, "birthDate").toString();
        if (date.length() != 10) {
            throw new IllegalArgumentException("La date de naissance doit être au format yyyy-MM-dd.");
        }
        return readId(requireSuccess(ADDAUTH,
                "ID:0|lastname:" + lastName + "|firstname:" + firstName + "|birthdate:" + date));
    }

    public int addSubject(String name) throws IOException, ObepRejectedException {
        validateListText(name, "Le sujet");
        return readId(requireSuccess(ADDSUBJ, "ID:0|name:" + name));
    }

    public int addBook(BookDraft book) throws IOException, ObepRejectedException {
        if (book.authorId() <= 0 || book.subjectId() <= 0) {
            throw new IllegalArgumentException("Les identifiants de l’auteur et du sujet doivent être positifs.");
        }
        validateText(book.title(), "Le titre", TITLE_LIMIT);
        validateText(book.isbn(), "L’ISBN", SHORT_TEXT_LIMIT);
        if (book.price().abs().compareTo(MAX_PRICE) > 0) {
            throw new IllegalArgumentException("Le prix dépasse la limite numérique du serveur.");
        }
        String price = book.price().setScale(2, RoundingMode.HALF_UP).toPlainString();
        String body = "ID:0|auth_id:" + book.authorId() + "|subj_id:" + book.subjectId()
                + "|pagecount:" + book.pageCount() + "|stock:" + book.stockQuantity()
                + "|price:" + price + "|publishyear:" + book.publishYear()
                + "|title:" + book.title() + "|isbn:" + book.isbn();
        return readId(requireSuccess(ADDBOOK, body));
    }

    @Override
    public void close() throws IOException {
        connection.close();
    }

    private boolean exchangeWithoutResponseBody(ObepFrame.Command command, String body) throws IOException {
        ObepFrame.Response response = connection.exchange(command, body);
        if (!response.body().isEmpty()) {
            throw new ProtocolException(command + " doit répondre sans contenu.");
        }
        return response.status() == ObepFrame.Status.SUCCESS;
    }

    private String requireSuccess(ObepFrame.Command command, String body) throws IOException, ObepRejectedException {
        ObepFrame.Response response = connection.exchange(command, body);
        if (response.status() == ObepFrame.Status.FAILURE) {
            if (!response.body().isEmpty()) {
                throw new ProtocolException(command + " doit répondre sans contenu après un refus.");
            }
            throw new ObepRejectedException(command);
        }
        return response.body();
    }

    private static String[] entries(String body) throws ProtocolException {
        if (body.isEmpty()) {
            return new String[0];
        }
        if (!body.endsWith("@")) {
            throw new ProtocolException("La liste OBEP doit se terminer par @.");
        }
        return body.substring(0, body.length() - 1).split("@", -1);
    }

    private static String[] fieldsOf(String entry, int expectedCount) throws ProtocolException {
        String[] fields = entry.split("\\|", -1);
        if (fields.length != expectedCount) {
            throw new ProtocolException("Nombre de champs inattendu dans une liste OBEP.");
        }
        return fields;
    }

    private static String value(String field, String name) throws ProtocolException {
        String prefix = name + ":";
        if (!field.startsWith(prefix)) {
            throw new ProtocolException("Champ OBEP attendu : " + name);
        }
        return field.substring(prefix.length());
    }

    private static int readId(String value) throws ProtocolException {
        try {
            int id = Integer.parseInt(value);
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException ignored) {
            // Both malformed and out-of-range values are protocol errors.
        }
        throw new ProtocolException("Identifiant OBEP positif attendu.");
    }

    private static void validateListText(String value, String label) {
        validateText(value, label, SHORT_TEXT_LIMIT);
        if (value.indexOf('@') >= 0) {
            throw new IllegalArgumentException(label + " ne peut pas contenir le séparateur de liste @.");
        }
    }

    private static void validateText(String value, String label, int byteLimit) {
        if (value == null || value.isEmpty() || value.getBytes(StandardCharsets.UTF_8).length > byteLimit
                || value.indexOf('|') >= 0 || value.indexOf('\0') >= 0
                || value.indexOf('\r') >= 0 || value.indexOf('\n') >= 0) {
            throw new IllegalArgumentException(label + " doit contenir entre 1 et " + byteLimit
                    + " octets UTF-8 sans séparateur de champ ni retour à la ligne.");
        }
    }
}
