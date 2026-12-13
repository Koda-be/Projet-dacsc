package purchase.client;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import purchase.model.Book;
import purchase.model.BookSearchVM;
import purchase.protocol.CaddyItemRequest;
import purchase.protocol.CaddyRequest;
import purchase.protocol.ClientRequest;
import purchase.protocol.ClientResponse;
import purchase.protocol.SelectBookRequest;
import purchase.protocol.SelectBookResponse;

final class PurchaseWindow extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final int STOCK_COLUMN = 3;

    private final transient PurchaseClient client;
    private final NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.FRANCE);
    private final JTextField lastName = new JTextField(13);
    private final JTextField firstName = new JTextField(13);
    private final JCheckBox newClient = new JCheckBox("Nouveau client");
    private final JButton identify = new JButton("Ouvrir la session");
    private final JLabel customer = new JLabel("Aucun client");

    private final JTextField title = new JTextField(12);
    private final JTextField authorLastName = new JTextField(12);
    private final JTextField authorFirstName = new JTextField(12);
    private final JTextField subject = new JTextField(12);
    private final JTextField maxPrice = new JTextField(8);
    private final JButton search = new JButton("Rechercher");
    private final TableModel catalogModel = new TableModel("Titre", "ISBN", "Prix", "Stock");
    private final JTable catalogTable = new JTable(catalogModel);
    private final JSpinner addQuantity = new JSpinner(new SpinnerNumberModel(1, 1, Integer.MAX_VALUE, 1));
    private final JButton add = new JButton("Ajouter au panier");

    private final TableModel cartModel = new TableModel("Livre", "Quantité", "Prix unitaire", "Sous-total");
    private final JTable cartTable = new JTable(cartModel);
    private final JSpinner removeQuantity = new JSpinner(new SpinnerNumberModel(1, 1, Integer.MAX_VALUE, 1));
    private final JButton remove = new JButton("Retirer");
    private final JButton empty = new JButton("Vider le panier");
    private final JButton cancel = new JButton("Annuler la session");
    private final JButton pay = new JButton("Confirmer le paiement");
    private final JLabel total = new JLabel();
    private final JLabel status = new JLabel("Identifiez le client pour commencer.");

    private final LinkedHashMap<Integer, CartLine> cart = new LinkedHashMap<>();
    private ArrayList<Book> results = new ArrayList<>();
    private Integer clientId;
    private boolean cartOpen;
    private boolean busy;

    PurchaseWindow(PurchaseClient client) {
        super("Librairie · Achat en magasin");
        this.client = client;

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JPanel workArea = new JPanel(new GridLayout(2, 1, 0, 8));
        workArea.add(catalogPanel());
        workArea.add(cartPanel());
        content.add(customerPanel(), BorderLayout.NORTH);
        content.add(workArea, BorderLayout.CENTER);
        content.add(status, BorderLayout.SOUTH);
        setContentPane(content);

        identify.addActionListener(event -> identifyClient());
        lastName.addActionListener(event -> identify.doClick());
        firstName.addActionListener(event -> identify.doClick());
        search.addActionListener(event -> searchBooks());
        add.addActionListener(event -> addBook());
        remove.addActionListener(event -> removeBook());
        empty.addActionListener(event -> cancelCart(false));
        cancel.addActionListener(event -> cancelCart(true));
        pay.addActionListener(event -> payCart());
        catalogTable.getSelectionModel().addListSelectionListener(event -> updateControls());
        cartTable.getSelectionModel().addListSelectionListener(event -> updateControls());

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                if (!busy && cart.isEmpty()) {
                    dispose();
                } else if (!busy) {
                    status.setText("Terminez la session par un paiement ou une annulation avant de fermer.");
                }
            }
        });
        renderCart();
        updateControls();
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    private JPanel customerPanel() {
        JPanel panel = section("Client");
        JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEADING));
        fields.add(new JLabel("Nom"));
        fields.add(lastName);
        fields.add(new JLabel("Prénom"));
        fields.add(firstName);
        fields.add(newClient);
        fields.add(identify);
        panel.add(fields, BorderLayout.CENTER);
        panel.add(customer, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel catalogPanel() {
        JPanel panel = section("Catalogue");
        JPanel filters = new JPanel(new GridLayout(1, 5, 6, 0));
        filters.add(labeled("Titre", title));
        filters.add(labeled("Nom de l’auteur", authorLastName));
        filters.add(labeled("Prénom de l’auteur", authorFirstName));
        filters.add(labeled("Sujet", subject));
        filters.add(labeled("Prix inférieur à (€)", maxPrice));
        JPanel top = new JPanel(new BorderLayout(6, 0));
        top.add(filters, BorderLayout.CENTER);
        JPanel action = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        action.add(search);
        top.add(action, BorderLayout.EAST);
        panel.add(top, BorderLayout.NORTH);
        panel.add(tablePane(catalogTable), BorderLayout.CENTER);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        controls.add(new JLabel("Quantité"));
        controls.add(addQuantity);
        controls.add(add);
        panel.add(controls, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel cartPanel() {
        JPanel panel = section("Panier");
        panel.add(tablePane(cartTable), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        buttons.add(new JLabel("Quantité"));
        buttons.add(removeQuantity);
        buttons.add(remove);
        buttons.add(empty);
        buttons.add(cancel);
        buttons.add(pay);
        JPanel controls = new JPanel(new BorderLayout());
        controls.add(total, BorderLayout.WEST);
        controls.add(buttons, BorderLayout.EAST);
        panel.add(controls, BorderLayout.SOUTH);
        return panel;
    }

    private static JPanel section(String title) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setBorder(BorderFactory.createTitledBorder(title));
        return panel;
    }

    private static JPanel labeled(String text, JTextField field) {
        JPanel panel = new JPanel(new BorderLayout(0, 2));
        JLabel label = new JLabel(text);
        label.setLabelFor(field);
        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private static JScrollPane tablePane(JTable table) {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setPreferredScrollableViewportSize(new Dimension(810, 150));
        table.getColumnModel().getColumn(0).setPreferredWidth(380);
        return new JScrollPane(table);
    }

    private void identifyClient() {
        String last = lastName.getText().strip();
        String first = firstName.getText().strip();
        if (last.isEmpty() || first.isEmpty()) {
            status.setText("Saisissez le nom et le prénom.");
            return;
        }
        send(new ClientRequest(last, first, newClient.isSelected()), ClientResponse.class, response -> {
            if (response.error() != null) {
                status.setText(response.error());
                return;
            }
            clientId = response.clientId();
            customer.setText("Client " + clientId + " — " + first + " " + last);
            status.setText("Saisissez vos critères ou lancez une recherche sans filtre.");
        });
    }

    private void searchBooks() {
        BigDecimal limit = null;
        String enteredPrice = maxPrice.getText().strip();
        if (!enteredPrice.isEmpty()) {
            try {
                limit = new BigDecimal(enteredPrice.replace(',', '.'));
                if (limit.signum() < 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                status.setText("Saisissez un prix positif ou laissez le champ vide.");
                return;
            }
        }

        BookSearchVM criteria = new BookSearchVM(null, filter(title), filter(authorLastName),
                filter(authorFirstName), filter(subject), limit);
        send(new SelectBookRequest(criteria), SelectBookResponse.class, response -> {
            if (response.error() != null) {
                status.setText(response.error());
                return;
            }
            results = response.books();
            catalogModel.setRowCount(0);
            for (Book book : results) {
                catalogModel.addRow(new Object[]{book.title(), book.isbn(), currency.format(book.price()),
                        book.stockQuantity()});
            }
            status.setText(results.isEmpty() ? "Aucun livre trouvé." : results.size() + " livre(s) trouvé(s).");
        });
    }

    private static String filter(JTextField field) {
        String value = field.getText().strip();
        return value.isEmpty() ? null : value;
    }

    private Integer readQuantity(JSpinner spinner) {
        try {
            spinner.commitEdit();
            return (Integer) spinner.getValue();
        } catch (java.text.ParseException e) {
            status.setText("Saisissez une quantité entière supérieure à zéro.");
            return null;
        }
    }

    private void addBook() {
        Integer quantity = readQuantity(addQuantity);
        if (quantity == null) {
            return;
        }
        Book book = results.get(catalogTable.getSelectedRow());
        send(new CaddyItemRequest(CaddyItemRequest.Command.ADD_CADDY_ITEM, clientId, book.id(), quantity),
                Boolean.class, accepted -> {
                    if (!accepted) {
                        status.setText("Ajout refusé. Relancez la recherche pour vérifier le stock.");
                        return;
                    }
                    CartLine line = cart.computeIfAbsent(book.id(), id -> new CartLine(book));
                    line.quantity += quantity;
                    cartOpen = true;
                    adjustStock(book.id(), -quantity);
                    renderCart();
                    status.setText("Livre ajouté au panier.");
                });
    }

    private void removeBook() {
        Integer quantity = readQuantity(removeQuantity);
        if (quantity == null) {
            return;
        }
        CartLine line = new ArrayList<>(cart.values()).get(cartTable.getSelectedRow());
        if (quantity > line.quantity) {
            status.setText("La quantité à retirer dépasse celle de la ligne.");
            return;
        }
        send(new CaddyItemRequest(CaddyItemRequest.Command.DEL_CADDY_ITEM, clientId, line.book.id(), quantity),
                Boolean.class, accepted -> {
                    if (!accepted) {
                        status.setText("Le serveur a refusé le retrait.");
                        return;
                    }
                    line.quantity -= quantity;
                    if (line.quantity == 0) {
                        cart.remove(line.book.id());
                    }
                    adjustStock(line.book.id(), quantity);
                    renderCart();
                    status.setText("Quantité retirée du panier.");
                });
    }

    private void cancelCart(boolean endSession) {
        send(new CaddyRequest(CaddyRequest.Command.CANCEL_CADDY, clientId), Boolean.class, accepted -> {
            if (!accepted && !(endSession && !cartOpen)) {
                status.setText("Le serveur n’a pas confirmé le vidage du panier.");
                return;
            }
            if (endSession) {
                resetSession("Session annulée. Vous pouvez accueillir un autre client.");
            } else {
                for (CartLine line : cart.values()) {
                    adjustStock(line.book.id(), line.quantity);
                }
                cart.clear();
                cartOpen = false;
                renderCart();
                status.setText("Panier vidé. La session reste ouverte.");
            }
        });
    }

    private void payCart() {
        int answer = JOptionPane.showConfirmDialog(this, "Le paiement a-t-il été effectué en magasin ?",
                "Confirmation du paiement", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        send(new CaddyRequest(CaddyRequest.Command.PAY_CADDY, clientId), Boolean.class, accepted -> {
            if (accepted) {
                resetSession("Paiement confirmé. Vous pouvez accueillir un autre client.");
            } else {
                status.setText("Le serveur a refusé le paiement.");
            }
        });
    }

    private void resetSession(String message) {
        clientId = null;
        cartOpen = false;
        cart.clear();
        results.clear();
        catalogModel.setRowCount(0);
        for (JTextField field : new JTextField[]{lastName, firstName, title, authorLastName, authorFirstName,
                subject, maxPrice}) {
            field.setText("");
        }
        newClient.setSelected(false);
        addQuantity.setValue(1);
        removeQuantity.setValue(1);
        customer.setText("Aucun client");
        renderCart();
        status.setText(message);
    }

    private void adjustStock(int bookId, int change) {
        for (int row = 0; row < results.size(); row++) {
            if (results.get(row).id() == bookId) {
                int displayed = (Integer) catalogModel.getValueAt(row, STOCK_COLUMN);
                catalogModel.setValueAt(Math.max(0, displayed + change), row, STOCK_COLUMN);
                return;
            }
        }
    }

    private void renderCart() {
        cartModel.setRowCount(0);
        BigDecimal amount = BigDecimal.ZERO;
        for (CartLine line : cart.values()) {
            BigDecimal price = line.book.price();
            BigDecimal subtotal = price.multiply(BigDecimal.valueOf(line.quantity));
            amount = amount.add(subtotal);
            cartModel.addRow(new Object[]{line.book.title(), line.quantity, currency.format(price),
                    currency.format(subtotal)});
        }
        total.setText("Total · " + currency.format(amount));
    }

    private void updateControls() {
        boolean canIdentify = !busy && clientId == null;
        boolean shopping = !busy && clientId != null;
        lastName.setEnabled(canIdentify);
        firstName.setEnabled(canIdentify);
        newClient.setEnabled(canIdentify);
        identify.setEnabled(canIdentify);
        for (JTextField field : new JTextField[]{title, authorLastName, authorFirstName, subject, maxPrice}) {
            field.setEnabled(shopping);
        }
        search.setEnabled(shopping);
        catalogTable.setEnabled(shopping);
        cartTable.setEnabled(shopping);
        addQuantity.setEnabled(shopping);
        removeQuantity.setEnabled(shopping);
        add.setEnabled(shopping && catalogTable.getSelectedRow() >= 0);
        remove.setEnabled(shopping && cartTable.getSelectedRow() >= 0);
        empty.setEnabled(shopping && cartOpen);
        cancel.setEnabled(shopping);
        pay.setEnabled(shopping && !cart.isEmpty());
    }

    private <T> void send(Object request, Class<T> type, Consumer<T> onResponse) {
        busy = true;
        updateControls();
        status.setText("Attente du serveur…");
        new Thread(() -> {
            try {
                T response = client.exchange(request, type);
                SwingUtilities.invokeLater(() -> {
                    busy = false;
                    onResponse.accept(response);
                    updateControls();
                });
            } catch (IOException | ClassNotFoundException | ClassCastException e) {
                SwingUtilities.invokeLater(() -> {
                    busy = false;
                    status.setText("Réponse du serveur indisponible. L’action n’a pas pu être confirmée.");
                    updateControls();
                });
            }
        }, "achat-requete").start();
    }

    private static final class CartLine {
        private final Book book;
        private int quantity;

        private CartLine(Book book) {
            this.book = book;
        }
    }

    private static final class TableModel extends DefaultTableModel {
        private static final long serialVersionUID = 1L;

        private TableModel(String... columns) {
            super(columns, 0);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    }
}
