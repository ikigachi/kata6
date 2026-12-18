package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Videogame;
import software.ulpgc.katas.architecture.VideogameStore;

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

public class SqliteVideogameStore implements VideogameStore {
    private static final String SELECT_FROM_YEAR = """
            SELECT id, title, year
            FROM videogames
            WHERE year >= ?
            ORDER BY year, id
            """;

    private final Connection connection;

    public static VideogameStore createWith(File file) throws SQLException, FileNotFoundException {
        if (!file.isFile()) {
            throw new FileNotFoundException("No se encuentra la base SQLite en " + file.getPath());
        }
        String url = "jdbc:sqlite:" + file.toURI().toASCIIString() + "?mode=ro";
        return new SqliteVideogameStore(DriverManager.getConnection(url));
    }

    private SqliteVideogameStore(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<Videogame> loadFromYear(int year) {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_FROM_YEAR)) {
            statement.setInt(1, year);
            try (ResultSet cursor = statement.executeQuery()) {
                List<Videogame> videogames = new ArrayList<>();
                while (cursor.next()) {
                    videogames.add(videogameFrom(cursor));
                }
                return videogames;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron leer los videojuegos (" + e.getMessage() + ")", e);
        }
    }

    private Videogame videogameFrom(ResultSet cursor) throws SQLException {
        return new Videogame(cursor.getInt("id"), cursor.getString("title"), cursor.getInt("year"));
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
