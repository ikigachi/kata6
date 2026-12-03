package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Movie;
import software.ulpgc.katas.architecture.MovieStore;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class InMemoryMovieStore implements MovieStore {
    private static final List<Movie> MOVIES = List.of(
            new Movie(1, "Jurassic Park", 1993),
            new Movie(2, "The Matrix", 1999),
            new Movie(3, "Spirited Away", 2001),
            new Movie(4, "Interstellar", 2014),
            new Movie(5, "Arrival", 2016)
    );

    @Override
    public Optional<Movie> load(int id) {
        return MOVIES.stream()
                .filter(movie -> movie.id() == id)
                .findFirst();
    }

    @Override
    public List<Movie> loadAll() {
        return MOVIES.stream()
                .sorted(Comparator.comparing(Movie::title).thenComparingInt(Movie::id))
                .toList();
    }

    @Override
    public void close() {
    }
}
