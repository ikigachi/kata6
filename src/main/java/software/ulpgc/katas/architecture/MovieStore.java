package software.ulpgc.katas.architecture;

import java.io.Closeable;
import java.util.List;
import java.util.Optional;

public interface MovieStore extends Closeable {
    Optional<Movie> load(int id);
    List<Movie> loadAll();
}
