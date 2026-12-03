CREATE TABLE IF NOT EXISTS movies (
    id INTEGER PRIMARY KEY,
    title TEXT NOT NULL,
    year INTEGER NOT NULL
);

INSERT INTO movies (id, title, year)
VALUES
    (1, 'Jurassic Park', 1993),
    (2, 'The Matrix', 1999),
    (3, 'Spirited Away', 2001),
    (4, 'Interstellar', 2014),
    (5, 'Arrival', 2016)
ON CONFLICT(id) DO NOTHING;
