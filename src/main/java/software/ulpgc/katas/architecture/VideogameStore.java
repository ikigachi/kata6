package software.ulpgc.katas.architecture;

import java.io.Closeable;
import java.util.List;

public interface VideogameStore extends Closeable {
    List<Videogame> loadFromYear(int year);
}
