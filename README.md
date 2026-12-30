<h1 align="center">Kata 6 · SQLite Persistence</h1>

<p align="center"><strong>One Java catalog, two ways to read it</strong><br>
List movies from SQLite, then run the same query against an in-memory catalog with <code>--memory</code>.</p>

<p align="center">
  <img alt="Java 26" src="https://img.shields.io/badge/Java-26-F89820?style=flat-square">
  <img alt="Maven 3.9.16" src="https://img.shields.io/badge/Maven-3.9.16-C71A36?style=flat-square">
  <img alt="SQLite" src="https://img.shields.io/badge/SQLite-3-003B57?style=flat-square">
  <img alt="SQLite JDBC 3.54.1.0" src="https://img.shields.io/badge/SQLite_JDBC-3.54.1.0-1769AA?style=flat-square">
</p>

<p align="center">
  <a href="#build-and-run">Quick start</a> ·
  <a href="#query-and-expected-output">Query and output</a> ·
  <a href="#explanatory-video">Video demo</a> ·
  <a href="#verification-and-tests">Tests</a>
</p>

## Table of contents

|     | Section |     | Section |
| :-: | ------- | :-: | ------- |
| 1 | [Objective](#objective) | 5 | [Structure and responsibilities](#structure-and-responsibilities) |
| 2 | [Requirements and dependencies](#requirements-and-dependencies) | 6 | [Versions and commit history](#versions-and-commit-history) |
| 3 | [Build and run](#build-and-run) | 7 | [Verification and tests](#verification-and-tests) |
| 4 | [Query and expected output](#query-and-expected-output) | 8 | [Explanatory video](#explanatory-video) |

## Objective

Read a movie catalog from SQLite while keeping database access out of the domain model. On `main`, the application prints five movies in alphabetical order. Each movie has an ID, a title and a release year.

Both adapters implement the same output port, `MovieStore`. The `--memory` flag changes which adapter `Main` creates. The call to `store.loadAll()` and the loop that prints the movies stay the same.

## Requirements and dependencies

| Requirement or dependency | Version | Purpose |
| --- | --- | --- |
| JDK | 26 or later | Compile and run the project targeting Java 26 |
| Maven | 3.9.16 | Resolve dependencies, compile the code and run `Main` |
| SQLite CLI (`sqlite3`) | 3.54.1 used for verification | Create the local database from the SQL script |
| Xerial SQLite JDBC | 3.54.1.0 | Connect Java to SQLite through JDBC |

Maven downloads [`org.xerial:sqlite-jdbc`](pom.xml) on the first build. SQLite runs locally. The examples below use Bash or Git Bash and require `git`, `java`, `mvn` and `sqlite3` on your `PATH`.

## Build and run

Clone the repository and run the movie version from the project root. Check that Apache Maven 3.9.16 uses JDK 26 or later. The run commands specify the Exec Maven Plugin version explicitly.

```bash
git clone https://github.com/ikigachi/kata6.git
cd kata6
git switch main
mvn --version
sqlite3 -bail db/sqlite/movies.db ".read db/sqlite/schema.sql"
mvn -q clean compile
mvn -q org.codehaus.mojo:exec-maven-plugin:3.6.4:java -Dexec.mainClass=software.ulpgc.katas.Main -Dexec.cleanupDaemonThreads=false
```

The [SQL script](db/sqlite/schema.sql) creates the `movies` table and inserts five rows. Running it again preserves existing rows with the same IDs. The generated database stays on your machine.

To run the in-memory version, use the same entry point with `--memory`.

```bash
mvn -q org.codehaus.mojo:exec-maven-plugin:3.6.4:java -Dexec.mainClass=software.ulpgc.katas.Main -Dexec.cleanupDaemonThreads=false -Dexec.args="--memory"
```

**IntelliJ IDEA.** Open [`pom.xml`](pom.xml) as a Maven project, select JDK 26 or later and run [`Main.java`](src/main/java/software/ulpgc/katas/Main.java) with the repository root as the working directory. Leave **Program arguments** empty for SQLite or enter `--memory` to use the in-memory catalog.

## Query and expected output

`SqliteMovieStore.loadAll()` orders the movies by title and uses the ID to break ties.

```sql
SELECT id, title, year
FROM movies
ORDER BY title, id;
```

Both adapters print the following lines with the supplied data.

```text
Movie[id=5, title=Arrival, year=2016]
Movie[id=4, title=Interstellar, year=2014]
Movie[id=1, title=Jurassic Park, year=1993]
Movie[id=3, title=Spirited Away, year=2001]
Movie[id=2, title=The Matrix, year=1999]
```

## Structure and responsibilities

| Component | Responsibility |
| --- | --- |
| [`Main`](src/main/java/software/ulpgc/katas/Main.java) | Select the adapter, print the results and report errors to the console. |
| [`Movie`](src/main/java/software/ulpgc/katas/architecture/Movie.java) | Represent a movie as a Java record with `id`, `title` and `year`. |
| [`MovieStore`](src/main/java/software/ulpgc/katas/architecture/MovieStore.java) | Define the output port with `load(int id)` and `loadAll()`. |
| [`SqliteMovieStore`](src/main/java/software/ulpgc/katas/infrastructure/SqliteMovieStore.java) | Open the database, execute queries and map each row to a `Movie`. |
| [`InMemoryMovieStore`](src/main/java/software/ulpgc/katas/infrastructure/InMemoryMovieStore.java) | Read the same five sample movies from a Java list and apply the same ordering. |

### From a row to a movie

After `cursor.next()` advances to a row, `movieFrom` reads each column by name. For the first row, the resulting record is `new Movie(5, "Arrival", 2016)`.

```java
private Movie movieFrom(ResultSet cursor) throws SQLException {
    return new Movie(cursor.getInt("id"), cursor.getString("title"), cursor.getInt("year"));
}
```

The SQLite adapter closes the statement and result set with try-with-resources. Only the mapped records reach `Main`, which closes the store when the query finishes. A failed query keeps the original `SQLException` as its cause and reports the error through `Main`.

## Versions and commit history

Each repetition starts from the [instructor's starter code](https://github.com/ikigachi/kata6/commit/b2c67dea28d36a4052d3ed6bb309fc2d19b9eb4e). The three versions keep the same structure and vary the catalog and query.

| Branch | Operation | Implementation commits |
| --- | --- | --- |
| [`main`](https://github.com/ikigachi/kata6/tree/main) · Movies, final version | `loadAll()` lists movies by title. | [`546e1e3`](https://github.com/ikigachi/kata6/commit/546e1e3c52c4795192cd9860423e305dcc152167) · [`f73d868`](https://github.com/ikigachi/kata6/commit/f73d868131d3f2b457f4f355315616a2710fde61) · [`e9207ff`](https://github.com/ikigachi/kata6/commit/e9207ff168eae20e9b0505dd5e52eed1ae0888fc) |
| [`book-version`](https://github.com/ikigachi/kata6/tree/book-version) · Books | `load(id)` looks up one book with `WHERE id = ?`. | [`37ac1f4`](https://github.com/ikigachi/kata6/commit/37ac1f48fec3ca797244828ca59da76fe32b7673) · [`de29ed6`](https://github.com/ikigachi/kata6/commit/de29ed6d8f92549aec6a6b86170bd17bf2440dc3) · [`70fe3ea`](https://github.com/ikigachi/kata6/commit/70fe3eaef84a77effdd7142bc39629dc43e65c92) · [`f04f5e4`](https://github.com/ikigachi/kata6/commit/f04f5e41d76f8203edc99919ee9e5f614de76617) |
| [`videogame-version`](https://github.com/ikigachi/kata6/tree/videogame-version) · Videogames | `loadFromYear(year)` includes the given year with `WHERE year >= ?`. | [`ae2f4d1`](https://github.com/ikigachi/kata6/commit/ae2f4d1bc2653ebad401933fab593816280e37e0) · [`61246e2`](https://github.com/ikigachi/kata6/commit/61246e2c3fcb2efe8ae765ee1e10d3d1b5dea559) · [`97bff12`](https://github.com/ikigachi/kata6/commit/97bff12873029f9d33ac64a880f3b8a4564ebf03) · [`1d2960f`](https://github.com/ikigachi/kata6/commit/1d2960f8c6c6ca849cf60a9bebc467aaecd5c9cb) |

### Run the other versions

Each branch has its own `db/sqlite/schema.sql`. Switch branches before creating the database. Run these commands from the repository root.

```bash
git switch book-version
sqlite3 -bail db/sqlite/books.db ".read db/sqlite/schema.sql"
mvn -q clean compile
mvn -q org.codehaus.mojo:exec-maven-plugin:3.6.4:java -Dexec.mainClass=software.ulpgc.katas.Main -Dexec.cleanupDaemonThreads=false -Dexec.args="3"
```

```bash
git switch videogame-version
sqlite3 -bail db/sqlite/videogames.db ".read db/sqlite/schema.sql"
mvn -q clean compile
mvn -q org.codehaus.mojo:exec-maven-plugin:3.6.4:java -Dexec.mainClass=software.ulpgc.katas.Main -Dexec.cleanupDaemonThreads=false -Dexec.args="2010"
```

To repeat either query in memory, use `-Dexec.args="--memory 3"` for books or `-Dexec.args="--memory 2010"` for videogames. The default book ID is `3` and the default year is `2010`.

## Verification and tests

The three sample queries were verified with Apache Maven 3.9.16 and JDK 26 using the Exec Maven Plugin 3.6.4. The original checks below used JDK 27, Maven 3.10.0 and SQLite 3.54.1. Each database was created from its branch's SQL script. The SQLite and in-memory runs produced identical standard output for the three sample queries.

| Branch | Input | Observed result |
| --- | --- | --- |
| `main` | All movies | Five records in alphabetical order, from *Arrival* to *The Matrix*. |
| `book-version` | ID `3` | `Book[id=3, name=1984, year=1949]` |
| `book-version` | ID `999` | `No book found with ID 999` |
| `videogame-version` | Year `2010` | *Portal 2* (2011), *The Legend of Zelda: Breath of the Wild* (2017) and *Hades* (2020). |
| `videogame-version` | Year `2011` | The same three games, including *Portal 2* at the cutoff. |
| `videogame-version` | Year `2030` | `No videogames released in or after 2030 were found.` |

### Missing database

Return to `main` after running the other versions. With the movie database created in [Build and run](#build-and-run), temporarily move it out of the way and run the SQLite query.

```bash
git switch main
mvn -q clean compile
(
  set -e
  backup_dir=$(mktemp -d)
  mv db/sqlite/movies.db "$backup_dir/movies.db"
  trap 'mv "$backup_dir/movies.db" db/sqlite/movies.db && rmdir "$backup_dir"' EXIT
  mvn -q org.codehaus.mojo:exec-maven-plugin:3.6.4:java -Dexec.mainClass=software.ulpgc.katas.Main -Dexec.cleanupDaemonThreads=false
)
```

The command exits with status `1` and the subshell restores the file on exit. Each branch reports the path of its missing SQLite database before attempting to open a connection.

```text
SQLite database not found at db/sqlite/movies.db
SQLite database not found at db/sqlite/books.db
SQLite database not found at db/sqlite/videogames.db
```

## Explanatory video

<a href="https://youtu.be/xYohFiLjqWU"><img src="https://i.ytimg.com/vi/xYohFiLjqWU/maxresdefault.jpg" alt="Kata 6 · SQLite Persistence video" width="480"></a>

[Watch the explanatory video on YouTube](https://youtu.be/xYohFiLjqWU).

The demo covers the SQL script, row mapping, the `MovieStore` port, switching adapters and the missing database check in under seven minutes.
