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

## Controller routes

Both `/api/profiles` and `/api/listings` support POST and GET at the base
path, GET, PUT and PATCH at `/{id}`, and GET at `/search?tag=ceramics`.
Use `GET /api/listings/by-owner/1` to list products for seller 1.

## Creating and updating records

Profiles use `shopName`, `email`, `description` and `tags`. Listings use
`name`, `description`, `tags` and `ownerId`. The owner must be an existing
profile. Each response includes the generated ID. Listings expose only the
owner's ID to keep the seller's contact details out of the listing.

POST and PUT require all editable fields. PUT keeps the ID from the URL.
PATCH leaves omitted fields and explicit `null` values unchanged. For example,
`{"name":"Tea mug"}` changes only the listing name. A supplied tag array
replaces the previous tags, so `{"tags":[]}` clears them.

Email addresses are trimmed and stored in lowercase. Tag searches ignore
case and match whole tags. Invalid input returns 400, a missing record
or owner returns 404, and a duplicate email returns 409.
