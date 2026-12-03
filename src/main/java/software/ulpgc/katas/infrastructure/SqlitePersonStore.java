package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonStore;

import java.io.File;
import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class SqlitePersonStore implements PersonStore {
    private final Connection connection;
    private final PreparedStatement statement;

    public static PersonStore createWith(File file) throws SQLException {
        return new SqlitePersonStore(file);
    }

    private static final String ADD_PERSON = """
            INSERT INTO people (id, name, birthday)
            VALUES (?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                name = excluded.name,
                birthday = excluded.birthday
            """;

    private SqlitePersonStore(File file) throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite:" + file.getAbsolutePath());
        connection.setAutoCommit(false);
        statement = connection.prepareStatement(ADD_PERSON);
    }

    @Override
    public Optional<Person> load(int id) {
        try (Stream<Person> stream = load("SELECT * FROM people WHERE id = " + id)) {
            return stream.findFirst();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Person> loadAll() {
        try (Stream<Person> stream = load("SELECT * FROM people")) {
            return stream.toList();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public void add(Person person) {
        try {
            executeStatementWith(person);
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void add(List<Person> people) {
        try {
            for (Person person : people) {
                executeStatementWith(person);
                connection.commit();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void executeStatementWith(Person person) throws SQLException {
        statement.setInt(1, person.id());
        statement.setString(2, person.name());
        statement.setLong(3, person.birthday().getEpochSecond());
        statement.executeUpdate();
    }

    private Stream<Person> load(String query) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet cursor = statement.executeQuery(query)) {
            return loadFrom(cursor);
        }
    }

    private Stream<Person> loadFrom(ResultSet cursor) throws SQLException {
        List<Person> result = new ArrayList<>();
        while (cursor.next()) {
            Person person = personFrom(cursor);
            result.add(person);
        }
        return result.stream();
    }

    private Person personFrom(ResultSet cursor) {
        try {
            return nextPersonIn(cursor);
        } catch (SQLException e) {
            return null;
        }
    }

    private Person nextPersonIn(ResultSet cursor) throws SQLException {
        return new Person(
                cursor.getInt("id"),
                cursor.getString("name"),
                Instant.ofEpochSecond(cursor.getLong("birthday")));
    }

    @Override
    public void close() {
        try {
            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
