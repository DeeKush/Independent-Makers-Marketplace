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

## Verify the API

Lab 02 verification passed on Java 17. All 14 Maven tests passed, including
the 26 HTTP requests in the restart test.

Run the [HTTP integration test](src/test/java/edu/sst/independentmakersmarketplace/MarketplaceApiTest.java)
on its own with the following PowerShell command.

```powershell
.\mvnw.cmd "-Dtest=MarketplaceApiTest" test
```

The test starts the application on a free loopback port and uses a temporary
H2 file. No running server or preloaded records are needed. It checks the
following behavior over HTTP.

| Request | Expected result |
| --- | --- |
| POST a seller and a listing | 201 with a generated ID and the submitted fields |
| GET each collection and each record | 200 with the expected DTO fields |
| PUT both records | 200 with the replacement fields and original IDs |
| PATCH one field on each record | 200 with other fields preserved, including fields sent as null |
| Search for mixed-case tags and partial tags | One exact match or an empty array |
| List by owner before and after creating a listing | An empty array, then the seller's listing |
| Send an incomplete PUT or blank product name | 400 |
| Read a missing record, create under an unknown owner or list by an unknown owner | 404 |
| Reuse an email with different capitalization | 409 |

The test then closes the application and starts it again against the same
file. It reads both updated records and verifies the listing still belongs
to the seller.
