CREATE TABLE IF NOT EXISTS videogames (
    id INTEGER PRIMARY KEY,
    title TEXT NOT NULL,
    year INTEGER NOT NULL
);

INSERT INTO videogames (id, title, year)
VALUES
    (1, 'Super Mario 64', 1996),
    (2, 'Half-Life 2', 2004),
    (3, 'Portal 2', 2011),
    (4, 'The Legend of Zelda: Breath of the Wild', 2017),
    (5, 'Hades', 2020)
ON CONFLICT(id) DO NOTHING;
