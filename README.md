# Independent Makers Marketplace

Lab 02 starts with a seller directory and a catalog of handmade products.
Each product belongs to one seller. Sellers have unique contact emails.
Both sellers and products can have multiple tags.

## Run locally

Use JDK 17 and set `JAVA_HOME` to its installation directory. The Maven wrapper
downloads Maven on the first run.

From the repository root in PowerShell, run

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

On macOS or Linux, use `sh mvnw test` and `sh mvnw spring-boot:run`.

The application stores its H2 database in `./data/marketplace.mv.db`.
Start it from the same directory to reuse the data. Hibernate creates the tables
on startup. The tests use a separate in-memory database.

Task 1 covers persistence. HTTP endpoints come in the next task.
