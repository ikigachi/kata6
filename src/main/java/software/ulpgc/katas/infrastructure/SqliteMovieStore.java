package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Movie;
import software.ulpgc.katas.architecture.MovieStore;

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

public class SqliteMovieStore implements MovieStore {
    private final Connection connection;

    public static MovieStore createWith(File file) throws SQLException, FileNotFoundException {
        if (!file.isFile()) {
            throw new FileNotFoundException("No se encuentra la base SQLite en " + file.getPath());
        }
        return new SqliteMovieStore(file);
    }

    private SqliteMovieStore(File file) throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite:" + file.getAbsolutePath());
    }

    @Override
    public Optional<Movie> load(int id) {
        String query = "SELECT id, title, year FROM movies WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, id);
            try (ResultSet cursor = statement.executeQuery()) {
                return cursor.next() ? Optional.of(movieFrom(cursor)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo leer la película " + id + " (" + e.getMessage() + ")", e);
        }
    }

    @Override
    public List<Movie> loadAll() {
        String query = "SELECT id, title, year FROM movies ORDER BY title, id";
        try (PreparedStatement statement = connection.prepareStatement(query);
             ResultSet cursor = statement.executeQuery()) {
            List<Movie> movies = new ArrayList<>();
            while (cursor.next()) {
                movies.add(movieFrom(cursor));
            }
            return movies;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron leer las películas (" + e.getMessage() + ")", e);
        }
    }

    private Movie movieFrom(ResultSet cursor) throws SQLException {
        return new Movie(cursor.getInt("id"), cursor.getString("title"), cursor.getInt("year"));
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
