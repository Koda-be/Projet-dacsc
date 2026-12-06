package controller;

import model.Author;
import model.Subject;
import network.ObepClient;
import network.ObepRejectedException;
import network.ServerAddress;
import view.EncoderWindow;

import javax.swing.SwingWorker;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.net.ProtocolException;
import java.net.SocketTimeoutException;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.BiConsumer;

/** Coordinates the Swing view and the OBEP session. State is owned by the EDT. */
public final class EncoderController {
    private static final int TIMEOUT_MILLIS = 5000;
    private static final String CATALOG_REFUSAL =
            "Ajout refusé par le serveur. Vérifiez notamment si l’entrée existe déjà.";
    private static final String BOOK_REFUSAL =
            "Livre refusé par le serveur. Vérifiez l’ISBN et les références d’auteur et de sujet.";

    private final EncoderWindow window;
    private final ServerAddress server;
    private ObepClient client;
    private boolean busy;
    // The login worker exposes its socket so window closure can unblock its reads.
    private volatile ObepClient pendingLogin;
    private volatile boolean closed;

    public EncoderController(EncoderWindow window, ServerAddress server) {
        this.window = window;
        this.server = server;
        showDisconnected();
        window.onLogin(this::requestLogin);
        window.onLogout(this::logout);
        window.onAddAuthor(this::requestAuthor);
        window.onAddSubject(this::requestSubject);
        window.onAddBook(this::requestBook);
        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                closed = true;
                closeQuietly(pendingLogin);
                closeQuietly(client);
                client = null;
            }
        });
    }

    private void requestLogin() {
        if (!busy && !closed && client == null) {
            window.askLogin().ifPresent(this::login);
        }
    }

    private void login(EncoderWindow.LoginInput input) {
        busy = true;
        window.setSessionControls(false, false, false, "Connexion et chargement des listes · " + server + "…");
        new SwingWorker<OpenedSession, Void>() {
            @Override
            protected OpenedSession doInBackground() throws IOException, ObepRejectedException {
                ObepClient candidate = null;
                boolean ready = false;
                try {
                    if (input.login().isEmpty() || input.password().length == 0) {
                        throw new IllegalArgumentException("Saisissez un identifiant et un mot de passe.");
                    }
                    candidate = new ObepClient(server.host(), server.port(), TIMEOUT_MILLIS, TIMEOUT_MILLIS);
                    pendingLogin = candidate;
                    if (closed) {
                        return null;
                    }
                    if (!candidate.login(input.login(), new String(input.password()))) {
                        return null;
                    }
                    List<Author> authors = candidate.getAuthors();
                    List<Subject> subjects = candidate.getSubjects();
                    ready = true;
                    return new OpenedSession(candidate, authors, subjects);
                } finally {
                    Arrays.fill(input.password(), '\0');
                    if (!ready) {
                        closeQuietly(candidate);
                    }
                }
            }

            @Override
            protected void done() {
                busy = false;
                pendingLogin = null;
                try {
                    OpenedSession authenticated = get();
                    if (closed || !window.isDisplayable()) {
                        if (authenticated != null) {
                            closeQuietly(authenticated.client());
                        }
                    } else if (authenticated == null) {
                        showDisconnected();
                        window.showError("Identifiant ou mot de passe refusé.");
                    } else {
                        client = authenticated.client();
                        window.setAuthors(authenticated.authors());
                        window.setSubjects(authenticated.subjects());
                        showConnected();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    failSession(e);
                } catch (ExecutionException e) {
                    failSession(e.getCause());
                }
            }
        }.execute();
    }

    private void logout() {
        if (busy || closed || client == null) {
            return;
        }
        ObepClient session = client;
        busy = true;
        window.setSessionControls(false, false, false, "Déconnexion de " + server + "…");
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws IOException {
                try (session) {
                    return session.logout();
                }
            }

            @Override
            protected void done() {
                busy = false;
                client = null;
                if (closed || !window.isDisplayable()) {
                    return;
                }
                showDisconnected();
                try {
                    if (!get()) {
                        window.showError("Déconnexion refusée par le serveur. La connexion locale est fermée.");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    showFailure(e);
                } catch (ExecutionException e) {
                    showFailure(e.getCause());
                }
            }
        }.execute();
    }

    private void requestAuthor() {
        if (busy || closed || client == null) {
            return;
        }
        window.askAuthor().ifPresent(input -> addCatalogEntry("Auteur",
                session -> session.addAuthor(input.lastName(), input.firstName(), input.birthDate()),
                ObepClient::getAuthors, (authors, id) -> {
                    window.setAuthors(authors);
                    authors.stream().filter(author -> author.id() == id).findFirst().ifPresent(window::selectAuthor);
                }));
    }

    private void requestSubject() {
        if (busy || closed || client == null) {
            return;
        }
        window.askSubject().ifPresent(name -> addCatalogEntry("Sujet",
                session -> session.addSubject(name), ObepClient::getSubjects, (subjects, id) -> {
                    window.setSubjects(subjects);
                    subjects.stream().filter(subject -> subject.id() == id).findFirst().ifPresent(window::selectSubject);
                }));
    }

    private <T> void addCatalogEntry(String label, CatalogRequest<Integer> insert, CatalogRequest<List<T>> reload,
                                     BiConsumer<List<T>, Integer> apply) {
        ObepClient session = client;
        busy = true;
        window.setSessionControls(false, false, false, "Ajout en cours…");
        new SwingWorker<CatalogUpdate<T>, Void>() {
            @Override
            protected CatalogUpdate<T> doInBackground() throws IOException, ObepRejectedException {
                int id = insert.send(session);
                try {
                    return new CatalogUpdate<>(id, reload.send(session), null);
                } catch (IOException | ObepRejectedException e) {
                    // The ID confirms the insert even if the following read fails.
                    return new CatalogUpdate<>(id, List.of(), e);
                }
            }

            @Override
            protected void done() {
                busy = false;
                if (closed || !window.isDisplayable()) {
                    return;
                }
                try {
                    CatalogUpdate<T> update = get();
                    String confirmation = label + " ajouté · ID " + update.id();
                    if (update.refreshFailure() != null) {
                        disconnect();
                        window.showError(confirmation + ". La liste n’a pas pu être rechargée. Reconnectez-vous.");
                        return;
                    }
                    apply.accept(update.entries(), update.id());
                    showConnected();
                    window.showConfirmation(confirmation);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    handleAddFailure(e, CATALOG_REFUSAL);
                } catch (ExecutionException e) {
                    handleAddFailure(e.getCause(), CATALOG_REFUSAL);
                }
            }
        }.execute();
    }

    private void requestBook() {
        if (busy || closed || client == null) {
            return;
        }
        EncoderWindow.BookInput input;
        try {
            input = window.readBook();
        } catch (IllegalArgumentException e) {
            window.showError(e.getMessage());
            return;
        }

        ObepClient session = client;
        busy = true;
        window.setSessionControls(false, false, false, "Ajout du livre en cours…");
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws IOException, ObepRejectedException {
                return session.addBook(input.draft());
            }

            @Override
            protected void done() {
                busy = false;
                if (closed || !window.isDisplayable()) {
                    return;
                }
                try {
                    int id = get();
                    window.showAddedBook(id, input.draft(), input.author(), input.subject());
                    window.clearBookForm();
                    showConnected();
                    window.showConfirmation("Livre ajouté · ID " + id);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    handleAddFailure(e, BOOK_REFUSAL);
                } catch (ExecutionException e) {
                    handleAddFailure(e.getCause(), BOOK_REFUSAL);
                }
            }
        }.execute();
    }

    private void handleAddFailure(Throwable failure, String refusalMessage) {
        if (failure instanceof ObepRejectedException) {
            showConnected();
            window.showError(refusalMessage);
        } else if (failure instanceof IllegalArgumentException) {
            showConnected();
            showFailure(failure);
        } else {
            disconnect();
            window.showError("Résultat de l’ajout inconnu. Reconnectez-vous et vérifiez les données avant de recommencer.");
        }
    }

    private void showConnected() {
        window.setSessionControls(false, true, true, "Connecté à " + server);
        window.updateBookAvailability();
    }

    private void disconnect() {
        closeQuietly(client);
        client = null;
        showDisconnected();
    }

    private void showDisconnected() {
        window.setSessionControls(true, false, false, "Déconnecté · " + server);
        window.setAuthors(List.of());
        window.setSubjects(List.of());
        window.clearBookForm();
        window.clearSessionBooks();
    }

    private void failSession(Throwable failure) {
        if (!closed && window.isDisplayable()) {
            showDisconnected();
            showFailure(failure);
        }
    }

    private void showFailure(Throwable failure) {
        String message = switch (failure) {
            case IllegalArgumentException e -> e.getMessage();
            case ObepRejectedException e -> "Chargement des listes refusé par le serveur (" + e.command()
                    + "). La session a été fermée.";
            case SocketTimeoutException e -> "Délai dépassé lors de la communication avec " + server + ".";
            case ProtocolException e -> "Réponse OBEP invalide de " + server + ".";
            default -> "La communication avec " + server + " a échoué.";
        };
        window.showError(message);
    }

    private static void closeQuietly(ObepClient session) {
        if (session != null) {
            try {
                session.close();
            } catch (IOException ignored) {
                // Nothing more can be sent when the session is being abandoned.
            }
        }
    }

    private record OpenedSession(ObepClient client, List<Author> authors, List<Subject> subjects) {
    }

    private record CatalogUpdate<T>(int id, List<T> entries, Exception refreshFailure) {
    }

    @FunctionalInterface
    private interface CatalogRequest<T> {
        T send(ObepClient client) throws IOException, ObepRejectedException;
    }
}
