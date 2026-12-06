package view;

import model.Author;
import model.BookDraft;
import model.Subject;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.Year;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

/** Swing components and form state for the encoding client. */
public final class EncoderWindow extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final int DEFAULT_YEAR = Year.now().getValue();
    private static final String[] BOOK_COLUMNS = {
            "ID", "Titre", "Auteur", "Sujet", "ISBN", "Pages", "Année", "Prix", "Stock"
    };

    private final JMenuItem login = new JMenuItem("Connexion…");
    private final JMenuItem logout = new JMenuItem("Déconnexion");
    private final JLabel status = new JLabel(" ");
    private final JTextField title = new JTextField(22);
    private final JTextField isbn = new JTextField(15);
    private final JSpinner pages = new JSpinner(new SpinnerNumberModel(1, 1, 2000, 1));
    private final JSpinner year = new JSpinner(new SpinnerNumberModel(DEFAULT_YEAR, 1900, 2100, 1));
    private final JSpinner price = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 999.99, 0.01));
    private final JSpinner stock = new JSpinner(new SpinnerNumberModel(0, 0, 1000, 1));
    private final JComboBox<Author> authors = new JComboBox<>();
    private final JComboBox<Subject> subjects = new JComboBox<>();
    private final JButton addAuthor = new JButton("Ajouter…");
    private final JButton addSubject = new JButton("Ajouter…");
    private final JButton addBook = new JButton("Ajouter le livre");
    private final JButton clear = new JButton("Vider les champs");
    private final DefaultTableModel books = new DefaultTableModel(BOOK_COLUMNS, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public EncoderWindow() {
        super("DACSC – Client d’encodage");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setJMenuBar(sessionMenu());

        pages.setEditor(new JSpinner.NumberEditor(pages, "0"));
        year.setEditor(new JSpinner.NumberEditor(year, "0"));
        price.setEditor(new JSpinner.NumberEditor(price, "0.00"));
        stock.setEditor(new JSpinner.NumberEditor(stock, "0"));
        authors.setPrototypeDisplayValue(new Author(0, "Nom de l’auteur", "Prénom", ""));
        subjects.setPrototypeDisplayValue(new Subject(0, "Nom du sujet"));
        DefaultListCellRenderer authorRenderer = new DefaultListCellRenderer();
        DefaultListCellRenderer subjectRenderer = new DefaultListCellRenderer();
        authors.setRenderer((list, value, index, selected, focused) -> authorRenderer
                .getListCellRendererComponent(list, value == null ? "" : authorName(value), index, selected, focused));
        subjects.setRenderer((list, value, index, selected, focused) -> subjectRenderer
                .getListCellRendererComponent(list, value == null ? "" : value.name(), index, selected, focused));
        clear.addActionListener(event -> clearBookForm());
        addAuthor.getAccessibleContext().setAccessibleName("Ajouter un auteur");
        addSubject.getAccessibleContext().setAccessibleName("Ajouter un sujet");

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.add(status, BorderLayout.NORTH);
        JPanel form = new JPanel(new GridLayout(1, 2, 14, 0));
        form.add(bookFields());
        form.add(catalogFields());
        top.add(form, BorderLayout.CENTER);
        content.add(top, BorderLayout.NORTH);
        content.add(sessionBooks(), BorderLayout.CENTER);
        setContentPane(content);

        setSessionControls(true, false, false, "Déconnecté");
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    public void onLogin(Runnable action) {
        login.addActionListener(event -> action.run());
    }

    public void onLogout(Runnable action) {
        logout.addActionListener(event -> action.run());
    }

    public void onAddAuthor(Runnable action) {
        addAuthor.addActionListener(event -> action.run());
    }

    public void onAddSubject(Runnable action) {
        addSubject.addActionListener(event -> action.run());
    }

    public void onAddBook(Runnable action) {
        addBook.addActionListener(event -> action.run());
    }

    public void setSessionControls(boolean canLogin, boolean canLogout, boolean canEdit, String message) {
        status.setText(message);
        login.setEnabled(canLogin);
        logout.setEnabled(canLogout);
        for (JComponent component : new JComponent[]{
                title, isbn, pages, year, price, stock, authors, subjects, addAuthor, addSubject, addBook, clear}) {
            component.setEnabled(canEdit);
        }
    }

    public void setAuthors(List<Author> values) {
        authors.setModel(new DefaultComboBoxModel<>(values.toArray(Author[]::new)));
    }

    public void setSubjects(List<Subject> values) {
        subjects.setModel(new DefaultComboBoxModel<>(values.toArray(Subject[]::new)));
    }

    public void updateBookAvailability() {
        authors.setEnabled(authors.getItemCount() > 0);
        subjects.setEnabled(subjects.getItemCount() > 0);
        addBook.setEnabled(authors.getSelectedItem() != null && subjects.getSelectedItem() != null);
    }

    public void selectAuthor(Author author) {
        authors.setSelectedItem(author);
    }

    public void selectSubject(Subject subject) {
        subjects.setSelectedItem(subject);
    }

    public Optional<LoginInput> askLogin() {
        JTextField name = new JTextField(18);
        JPasswordField password = new JPasswordField(18);
        return confirmForm("Connexion", new String[]{"Identifiant", "Mot de passe"}, name, password)
                ? Optional.of(new LoginInput(name.getText().strip(), password.getPassword())) : Optional.empty();
    }

    public Optional<AuthorInput> askAuthor() {
        JTextField lastName = new JTextField(18);
        JTextField firstName = new JTextField(18);
        JTextField birthDate = new JTextField(18);
        String[] labels = {"Nom", "Prénom", "Naissance (AAAA-MM-JJ)"};
        while (confirmForm("Nouvel auteur", labels, lastName, firstName, birthDate)) {
            if (lastName.getText().isBlank() || firstName.getText().isBlank()) {
                showError("Saisissez le nom et le prénom.");
                continue;
            }
            try {
                return Optional.of(new AuthorInput(lastName.getText().strip(), firstName.getText().strip(),
                        LocalDate.parse(birthDate.getText().strip())));
            } catch (DateTimeParseException e) {
                showError("Saisissez une date valide au format AAAA-MM-JJ.");
            }
        }
        return Optional.empty();
    }

    public Optional<String> askSubject() {
        JTextField name = new JTextField(18);
        while (confirmForm("Nouveau sujet", new String[]{"Nom"}, name)) {
            if (!name.getText().isBlank()) {
                return Optional.of(name.getText().strip());
            }
            showError("Saisissez le nom du sujet.");
        }
        return Optional.empty();
    }

    public BookInput readBook() {
        Author author = (Author) authors.getSelectedItem();
        Subject subject = (Subject) subjects.getSelectedItem();
        if (author == null || subject == null) {
            throw new IllegalArgumentException("Sélectionnez un auteur et un sujet.");
        }
        if (title.getText().isBlank() || isbn.getText().isBlank()) {
            throw new IllegalArgumentException("Saisissez le titre et l’ISBN.");
        }
        try {
            for (JSpinner spinner : new JSpinner[]{pages, stock, price, year}) {
                spinner.commitEdit();
            }
        } catch (ParseException e) {
            throw new IllegalArgumentException("Vérifiez les valeurs des pages, du stock, du prix et de l’année.", e);
        }
        BookDraft draft = new BookDraft(author.id(), subject.id(), (Integer) pages.getValue(), (Integer) stock.getValue(),
                BigDecimal.valueOf((Double) price.getValue()), (Integer) year.getValue(),
                title.getText().strip(), isbn.getText().strip());
        return new BookInput(draft, author, subject);
    }

    public void showAddedBook(int id, BookDraft book, Author author, Subject subject) {
        books.addRow(new Object[]{id, book.title(), authorName(author), subject.name(), book.isbn(),
                book.pageCount(), book.publishYear(), book.price(), book.stockQuantity()});
    }

    public void clearBookForm() {
        title.setText("");
        isbn.setText("");
        pages.setValue(1);
        year.setValue(DEFAULT_YEAR);
        price.setValue(0.0);
        stock.setValue(0);
        for (JSpinner spinner : new JSpinner[]{pages, year, price, stock}) {
            ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().setValue(spinner.getValue());
        }
    }

    public void clearSessionBooks() {
        books.setRowCount(0);
    }

    public void showConfirmation(String message) {
        JOptionPane.showMessageDialog(this, message, "Confirmation", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    private JMenuBar sessionMenu() {
        JMenuBar bar = new JMenuBar();
        JMenu session = new JMenu("Session");
        JMenuItem quit = new JMenuItem("Quitter");
        quit.addActionListener(event -> dispose());
        session.add(login);
        session.add(logout);
        session.addSeparator();
        session.add(quit);
        bar.add(session);
        return bar;
    }

    private JPanel bookFields() {
        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBorder(BorderFactory.createTitledBorder("Livre"));
        addField(fields, 0, "Titre", title, null);
        addField(fields, 1, "ISBN", isbn, null);
        addField(fields, 2, "Pages", pages, null);
        addField(fields, 3, "Année de publication", year, null);
        addField(fields, 4, "Prix", price, null);
        addField(fields, 5, "Stock", stock, clear);
        return fields;
    }

    private JPanel catalogFields() {
        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBorder(BorderFactory.createTitledBorder("Auteur et sujet"));
        addField(fields, 0, "Auteur", authors, addAuthor);
        addField(fields, 1, "Sujet", subjects, addSubject);
        GridBagConstraints action = constraints(1, 2);
        action.gridwidth = 2;
        action.fill = GridBagConstraints.HORIZONTAL;
        fields.add(addBook, action);
        return fields;
    }

    private JPanel sessionBooks() {
        JTable table = new JTable(books);
        table.setFillsViewportHeight(true);
        table.setRowHeight(22);
        table.getTableHeader().setReorderingAllowed(false);
        table.setPreferredScrollableViewportSize(new Dimension(900, 155));
        int[] widths = {40, 240, 150, 125, 120, 55, 55, 60, 55};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        JPanel section = new JPanel(new BorderLayout());
        section.setBorder(BorderFactory.createTitledBorder("Livres encodés pendant cette session"));
        section.add(new JScrollPane(table), BorderLayout.CENTER);
        return section;
    }

    private boolean confirmForm(String heading, String[] labels, JComponent... inputs) {
        JPanel panel = new JPanel(new GridBagLayout());
        for (int i = 0; i < inputs.length; i++) {
            addField(panel, i, labels[i], inputs[i], null);
        }
        return JOptionPane.showConfirmDialog(this, panel, heading, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    private static void addField(JPanel panel, int row, String name, JComponent input, JButton action) {
        JLabel label = new JLabel(name);
        label.setLabelFor(input);
        panel.add(label, constraints(0, row));
        GridBagConstraints field = constraints(1, row);
        field.fill = GridBagConstraints.HORIZONTAL;
        field.weightx = 1;
        panel.add(input, field);
        if (action != null) {
            panel.add(action, constraints(2, row));
        }
    }

    private static GridBagConstraints constraints(int column, int row) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = column;
        constraints.gridy = row;
        constraints.anchor = GridBagConstraints.LINE_START;
        constraints.insets = new Insets(3, 5, 3, 5);
        return constraints;
    }

    private static String authorName(Author author) {
        return (author.firstName() + " " + author.lastName()).strip();
    }

    public record LoginInput(String login, char[] password) {
    }

    public record AuthorInput(String lastName, String firstName, LocalDate birthDate) {
    }

    public record BookInput(BookDraft draft, Author author, Subject subject) {
    }
}
