package edu.sst.independentmakersmarketplace;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class MarketplaceApiTest {
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper json = new ObjectMapper();
    private String baseUrl;

    @TempDir
    Path directory;

    private ConfigurableApplicationContext startServer() {
        String database = directory.resolve("marketplace").toString().replace('\\', '/');
        var context = SpringApplication.run(IndependentMakersMarketplaceApplication.class,
                "--server.address=127.0.0.1", "--server.port=0",
                "--spring.datasource.url=jdbc:h2:file:" + database);
        var server = (WebServerApplicationContext) context;
        baseUrl = "http://127.0.0.1:" + server.getWebServer().getPort() + "/api";
        return context;
    }

    @Test
    void verifyMarketplaceAndRestart() throws Exception {
        ObjectNode seller;
        ObjectNode mug;
        try (var server = startServer()) {
            seller = verifyProfiles();
            int ownerId = seller.get("id").asInt();
            assertEquals(json.createArrayNode(), get("/listings/by-owner/" + ownerId));
            mug = verifyListings(ownerId);
            verifyErrors(ownerId);
        }

        try (var server = startServer()) {
            assertEquals(seller, get("/profiles/" + seller.get("id")));
            assertEquals(mug, get("/listings/" + mug.get("id")));
            assertEquals(json.createArrayNode().add(mug), get("/listings/by-owner/" + seller.get("id")));
        }
    }

    private ObjectNode verifyProfiles() throws Exception {
        String body = """
                {"shopName":"Clay Studio","email":"clay@example.test",
                 "description":"Makes ceramic kitchenware","tags":["ceramics"]}
                """;
        int id = create("/profiles", body);
        String path = "/profiles/" + id;
        String replacement = """
                {"shopName":"Clay Works","email":"clay@example.test",
                 "description":"Handmade pottery","tags":["pottery"]}
                """;
        ObjectNode expected = withId(replacement, id);
        assertEquals(expected, request("PUT", path, replacement, 200));
        expected.put("description", "Small batch pottery");
        assertEquals(expected, request("PATCH", path, """
                {"description":"Small batch pottery","email":null}
                """, 200));
        verifyReads("/profiles", expected, "PoTtErY", "pot");
        return expected;
    }

    private ObjectNode verifyListings(int ownerId) throws Exception {
        String body = """
                {"name":"Glazed tea mug","description":"Handmade blue stoneware mug",
                 "tags":["drinkware"],"ownerId":%d}
                """.formatted(ownerId);
        int id = create("/listings", body);
        String path = "/listings/" + id;
        String replacement = """
                {"name":"Tea mug","description":"Blue glaze","tags":["cups"],"ownerId":%d}
                """.formatted(ownerId);
        ObjectNode expected = withId(replacement, id);
        assertEquals(expected, request("PUT", path, replacement, 200));
        expected.put("name", "Blue tea mug");
        assertEquals(expected, request("PATCH", path, """
                {"name":"Blue tea mug","ownerId":null}
                """, 200));
        verifyReads("/listings", expected, "CuPs", "cup");
        assertEquals(json.createArrayNode().add(expected), get("/listings/by-owner/" + ownerId));
        return expected;
    }

    private void verifyErrors(int ownerId) throws Exception {
        request("POST", "/profiles", """
                {"shopName":"Another shop","email":"CLAY@example.test","description":"Art","tags":[]}
                """, 409);
        request("PUT", "/profiles/" + ownerId, """
                {"shopName":"Incomplete"}
                """, 400);
        request("POST", "/listings", """
                {"name":" ","description":"Mug","tags":[],"ownerId":%d}
                """.formatted(ownerId), 400);
        request("POST", "/listings", """
                {"name":"Mug","description":"Mug","tags":[],"ownerId":99999}
                """, 404);
        request("GET", "/profiles/99999", null, 404);
        request("GET", "/listings/99999", null, 404);
        request("GET", "/listings/by-owner/99999", null, 404);
    }

    private void verifyReads(String path, ObjectNode expected, String tag, String partial) throws Exception {
        var results = json.createArrayNode().add(expected);
        assertEquals(expected, get(path + "/" + expected.get("id")));
        assertEquals(results, get(path));
        assertEquals(results, get(path + "/search?tag=" + tag));
        assertEquals(json.createArrayNode(), get(path + "/search?tag=" + partial));
    }

    private int create(String path, String body) throws Exception {
        JsonNode created = request("POST", path, body, 201);
        int id = created.path("id").asInt();
        assertTrue(id > 0);
        assertEquals(withId(body, id), created);
        return id;
    }

    private ObjectNode withId(String body, int id) {
        return ((ObjectNode) json.readTree(body)).put("id", id);
    }

    private JsonNode get(String path) throws Exception {
        return request("GET", path, null, 200);
    }

    private JsonNode request(String method, String path, String body, int status) throws Exception {
        var payload = body == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body);
        var request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .method(method, payload)
                .build();
        var response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(status, response.statusCode(), () -> method + " " + path + " returned " + response.body());
        return json.readTree(response.body());
    }
}
