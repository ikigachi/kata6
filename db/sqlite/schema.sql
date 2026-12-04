CREATE TABLE IF NOT EXISTS books (
    id INTEGER PRIMARY KEY,
    title TEXT NOT NULL,
    year INTEGER NOT NULL
);

INSERT INTO books (id, title, year)
VALUES
    (1, 'Don Quijote de la Mancha', 1605),
    (2, 'El Principito', 1943),
    (3, '1984', 1949),
    (4, 'Orgullo y prejuicio', 1813),
    (5, 'Fahrenheit 451', 1953)
ON CONFLICT(id) DO NOTHING;