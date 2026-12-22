# Independent Makers Marketplace

Lab 02 starts with a seller directory and a catalog of handmade products.
Each product belongs to one seller. Sellers have unique contact emails.
Both sellers and products can have multiple tags.

## Run locally

Use JDK 17 and set `JAVA_HOME` to its installation directory. The first run
needs internet access for the Maven wrapper and dependencies. Spring Boot
starts on `http://localhost:8080`. H2 runs inside the application.

From the repository root in PowerShell, run

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

On macOS or Linux, use `sh mvnw test` and `sh mvnw spring-boot:run`.

The JDBC URL `jdbc:h2:file:./data/marketplace` stores records in
`./data/marketplace.mv.db`. Hibernate creates the tables on startup.
Stop the application with Ctrl+C and restart from the same directory to
reuse the data. Tests use isolated in-memory or temporary file databases.

## Try the API in Postman

1. Start the application and import the [Lab 02 collection](postman/Independent-Makers-Marketplace.postman_collection.json) into Postman.
2. Keep `baseUrl` at `http://localhost:8080` or change it to your local server address.
3. Run all 22 requests in order. The collection generates a fresh email and
   saves the returned `profileId` and `listingId`. No environment is required.

Each run adds one seller and one listing. The last seven requests check
expected errors, including a duplicate email and an unknown owner.
To keep demo data separate, use this startup command in place of the default.

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.datasource.url=jdbc:h2:file:./data/demo"
```

## Endpoint examples

Send JSON bodies with `Content-Type: application/json`. Create a seller with
`POST /api/profiles`.

```json
{
  "shopName": "Clay Studio",
  "email": "clay@example.test",
  "description": "Makes ceramic kitchenware",
  "tags": ["ceramics"]
}
```

Use the returned `id` as `ownerId` in `POST /api/listings`. Both creates
return 201 and include the generated ID in the response.

```json
{
  "name": "Glazed tea mug",
  "description": "Handmade blue stoneware mug",
  "tags": ["drinkware"],
  "ownerId": 1
}
```

Replace the example IDs with the values from the two responses.

| Operation | Seller profiles | Product listings |
| --- | --- | --- |
| List | `GET /api/profiles` | `GET /api/listings` |
| Retrieve | `GET /api/profiles/1` | `GET /api/listings/1` |
| Replace | `PUT /api/profiles/1` | `PUT /api/listings/1` |
| Update fields | `PATCH /api/profiles/1` | `PATCH /api/listings/1` |
| Search | `GET /api/profiles/search?tag=Ceramics` | `GET /api/listings/search?tag=Drinkware` |
| List by seller | — | `GET /api/listings/by-owner/1` |

Successful reads and updates return 200. An existing seller without listings
returns an empty array at the by-owner endpoint.

## DTO and update decisions

Each resource has separate create, replace, patch and response records.
Request DTOs exclude generated IDs. The service maps entities to response
DTOs inside a transaction and copies the tags into a set to avoid duplicates.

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
the 26 HTTP requests in the restart test. A separate local HTTP replay of
the Postman collection passed all 22 requests twice against the same H2
database, including the expected 400, 404 and 409 responses.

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
