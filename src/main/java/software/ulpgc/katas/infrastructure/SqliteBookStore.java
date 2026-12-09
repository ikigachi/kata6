package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Book;
import software.ulpgc.katas.architecture.BookStore;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteBookStore implements BookStore {
    private static final String UPSERT_SQL = """
            INSERT INTO books (id, title, year)
            VALUES (?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                title = excluded.title,
                year = excluded.year
            """;

    private final Connection connection;

    public static BookStore createWith(File file) throws SQLException, FileNotFoundException {
        if (!file.isFile()) {
            throw new FileNotFoundException("No se encuentra la base SQLite en " + file.getPath());
        }
        String url = "jdbc:sqlite:" + file.toURI().toASCIIString() + "?mode=rw";
        return new SqliteBookStore(DriverManager.getConnection(url));
    }

    private SqliteBookStore(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Optional<Book> load(int id) {
        String query = "SELECT id, title, year FROM books WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, id);
            try (ResultSet cursor = statement.executeQuery()) {
                return cursor.next() ? Optional.of(bookFrom(cursor)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo leer el libro " + id + " (" + e.getMessage() + ")", e);
        }
    }

    @Override
    public List<Book> loadAll() {
        String query = "SELECT id, title, year FROM books ORDER BY id";
        try (PreparedStatement statement = connection.prepareStatement(query);
             ResultSet cursor = statement.executeQuery()) {
            List<Book> books = new ArrayList<>();
            while (cursor.next()) {
                books.add(bookFrom(cursor));
            }
            return books;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron leer los libros (" + e.getMessage() + ")", e);
        }
    }

    @Override
    public void add(Book book) {
        add(List.of(book));
    }

    @Override
    public void add(List<Book> books) {
        List<Book> batch = List.copyOf(books);
        if (batch.isEmpty()) return;
        try {
            connection.setAutoCommit(false);
            try {
                writeBatch(batch);
                connection.commit();
            } catch (SQLException e) {
                rollback(e);
                throw e;
            }
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron guardar los libros (" + e.getMessage() + ")", e);
        }
    }

    private void writeBatch(List<Book> books) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPSERT_SQL)) {
            for (Book book : books) {
                statement.setInt(1, book.id());
                statement.setString(2, book.name());
                statement.setInt(3, book.year());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private Book bookFrom(ResultSet cursor) throws SQLException {
        return new Book(cursor.getInt("id"), cursor.getString("title"), cursor.getInt("year"));
    }

    private void rollback(SQLException failure) {
        try {
            connection.rollback();
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            failure.addSuppressed(e);
            try {
                connection.close();
            } catch (SQLException closeError) {
                failure.addSuppressed(closeError);
            }
        }
    }

    @Override
    public void close() throws IOException {
        try {
            connection.close();
        } catch (SQLException e) {
            throw new IOException("No se pudo cerrar la base SQLite (" + e.getMessage() + ")", e);
        }
    }
}
