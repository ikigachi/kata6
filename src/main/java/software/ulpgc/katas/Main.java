package software.ulpgc.katas;

import software.ulpgc.katas.architecture.Videogame;
import software.ulpgc.katas.architecture.VideogameStore;
import software.ulpgc.katas.infrastructure.InMemoryVideogameStore;
import software.ulpgc.katas.infrastructure.SqliteVideogameStore;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        boolean useMemory = args.length > 0 && args[0].equals("--memory");
        int yearIndex = useMemory ? 1 : 0;
        if (args.length > yearIndex + 1) {
            System.err.println("Usage: Main [--memory] [year]");
            System.exit(2);
            return;
        }

        try {
            int year = args.length == yearIndex ? 2010 : Integer.parseInt(args[yearIndex]);
            try (VideogameStore store = useMemory
                    ? new InMemoryVideogameStore()
                    : SqliteVideogameStore.createWith(new File("db/sqlite/videogames.db"))) {
                List<Videogame> videogames = store.loadFromYear(year);
                if (videogames.isEmpty()) {
                    System.out.println("No videogames released in or after " + year + " were found.");
                }
                for (Videogame videogame : videogames) {
                    System.out.println(videogame);
                }
            }
        } catch (NumberFormatException e) {
            System.err.println("The year must be an integer.");
            System.exit(2);
        } catch (IOException | SQLException | IllegalStateException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }
}
