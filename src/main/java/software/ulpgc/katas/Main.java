package software.ulpgc.katas;

import software.ulpgc.katas.architecture.Movie;
import software.ulpgc.katas.architecture.MovieStore;
import software.ulpgc.katas.infrastructure.InMemoryMovieStore;
import software.ulpgc.katas.infrastructure.SqliteMovieStore;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        boolean useMemory = args.length == 1 && args[0].equals("--memory");
        if (args.length > 0 && !useMemory) {
            System.err.println("Run Main without arguments for SQLite, or use --memory for the in-memory catalog.");
            System.exit(2);
        }

        try (MovieStore store = useMemory
                ? new InMemoryMovieStore()
                : SqliteMovieStore.createWith(new File("db/sqlite/movies.db"))) {
            for (Movie movie : store.loadAll()) {
                System.out.println(movie);
            }
        } catch (IOException | SQLException | IllegalStateException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }
}
