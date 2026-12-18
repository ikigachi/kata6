package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Videogame;
import software.ulpgc.katas.architecture.VideogameStore;

import java.util.Comparator;
import java.util.List;

public class InMemoryVideogameStore implements VideogameStore {
    private static final List<Videogame> VIDEOGAMES = List.of(
            new Videogame(1, "Super Mario 64", 1996),
            new Videogame(2, "Half-Life 2", 2004),
            new Videogame(3, "Portal 2", 2011),
            new Videogame(4, "The Legend of Zelda: Breath of the Wild", 2017),
            new Videogame(5, "Hades", 2020)
    );

    @Override
    public List<Videogame> loadFromYear(int year) {
        return VIDEOGAMES.stream()
                .filter(videogame -> videogame.year() >= year)
                .sorted(Comparator.comparingInt(Videogame::year).thenComparingInt(Videogame::id))
                .toList();
    }

    @Override
    public void close() {
    }
}
