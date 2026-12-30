# Kata 6 · Videogames

![Java 26](https://img.shields.io/badge/Java-26-orange?style=flat-square)
![Maven 3.9.16](https://img.shields.io/badge/Maven-3.9.16-C71A36?style=flat-square)

List videogames released in or after a given year. The default year is 2010. The same query runs against SQLite or an in-memory catalog.

## Build and run

Use JDK 26 or later and Apache Maven 3.9.16. The SQLite example also needs the `sqlite3` command. Run the following in Bash or Git Bash from the repository root. Check the Maven and Java versions before compiling.

```bash
mvn --version
mvn -q clean compile
sqlite3 -bail db/sqlite/videogames.db ".read db/sqlite/schema.sql"
mvn -q org.codehaus.mojo:exec-maven-plugin:3.6.4:java -Dexec.mainClass=software.ulpgc.katas.Main -Dexec.cleanupDaemonThreads=false -Dexec.args="2010"
```

The [SQL script](db/sqlite/schema.sql) creates the table and loads five sample records. Maven resolves the SQLite JDBC driver declared in [pom.xml](pom.xml). The run commands specify the Exec Maven Plugin version explicitly.

## Compare with the in-memory catalog

After compilation, run the same query with `--memory`. This command also works without the SQLite database.

```bash
mvn -q org.codehaus.mojo:exec-maven-plugin:3.6.4:java -Dexec.mainClass=software.ulpgc.katas.Main -Dexec.cleanupDaemonThreads=false -Dexec.args="--memory 2010"
```

Both commands should list *Portal 2*, *The Legend of Zelda: Breath of the Wild* and *Hades* in that order. Try `2011` to check the inclusive boundary or `2030` to check the empty result.

[Verification for all three branches and the movie demo](https://github.com/ikigachi/kata6/tree/main#verification-and-tests)
