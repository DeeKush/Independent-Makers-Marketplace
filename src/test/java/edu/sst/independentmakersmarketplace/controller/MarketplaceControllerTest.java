package edu.sst.independentmakersmarketplace.controller;

import edu.sst.independentmakersmarketplace.dto.*;
import edu.sst.independentmakersmarketplace.service.ProductService;
import edu.sst.independentmakersmarketplace.service.SellerProfileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;

import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({SellerProfileController.class, ProductController.class})
class MarketplaceControllerTest {
    @MockitoBean
    SellerProfileService profiles;

    @MockitoBean
    ProductService listings;

    private MockMvc mvc;

    @BeforeEach
    void setUp(@Autowired WebApplicationContext context) {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void profileRoutes() throws Exception {
        String json = """
                {"shopName":"Clay Studio","email":"clay@example.test","description":"Pottery","tags":["ceramics"]}
                """;
        Set<String> tags = Set.of("ceramics");
        var studio = new SellerProfileResponse(1L, "Clay Studio", "clay@example.test", "Pottery", tags);
        when(profiles.create(new SellerProfileCreateRequest("Clay Studio", "clay@example.test", "Pottery", tags)))
                .thenReturn(studio);
        when(profiles.findAll()).thenReturn(List.of(studio));
        when(profiles.findById(1L)).thenReturn(studio);
        when(profiles.replace(1L, new SellerProfileReplaceRequest("Clay Studio", "clay@example.test", "Pottery", tags)))
                .thenReturn(studio);
        when(profiles.patch(1L, new SellerProfilePatchRequest(null, null, "Pottery", null))).thenReturn(studio);
        when(profiles.searchByTag("Ceramics")).thenReturn(List.of(studio));

        mvc.perform(post("/api/profiles").contentType(APPLICATION_JSON).content(json))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(1));
        mvc.perform(get("/api/profiles"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].shopName").value("Clay Studio"));
        mvc.perform(get("/api/profiles/1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("clay@example.test"));
        mvc.perform(put("/api/profiles/1").contentType(APPLICATION_JSON).content(json))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));
        mvc.perform(patch("/api/profiles/1").contentType(APPLICATION_JSON).content("{\"description\":\"Pottery\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.description").value("Pottery"));
        mvc.perform(get("/api/profiles/search").param("tag", "Ceramics"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void listingRoutes() throws Exception {
        String json = """
                {"name":"Mug","description":"Stoneware","tags":["drinkware"],"ownerId":1}
                """;
        Set<String> tags = Set.of("drinkware");
        var mug = new ProductResponse(2L, "Mug", "Stoneware", tags, 1L);
        when(listings.create(new ProductCreateRequest("Mug", "Stoneware", tags, 1L))).thenReturn(mug);
        when(listings.findAll()).thenReturn(List.of(mug));
        when(listings.findById(2L)).thenReturn(mug);
        when(listings.replace(2L, new ProductReplaceRequest("Mug", "Stoneware", tags, 1L))).thenReturn(mug);
        when(listings.patch(2L, new ProductPatchRequest("Mug", null, null, null))).thenReturn(mug);
        when(listings.searchByTag("drinkware")).thenReturn(List.of(mug));
        when(listings.findByOwnerId(1L)).thenReturn(List.of(mug));

        mvc.perform(post("/api/listings").contentType(APPLICATION_JSON).content(json))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(2));
        mvc.perform(get("/api/listings"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].name").value("Mug"));
        mvc.perform(get("/api/listings/2"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ownerId").value(1));
        mvc.perform(put("/api/listings/2").contentType(APPLICATION_JSON).content(json))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(2));
        mvc.perform(patch("/api/listings/2").contentType(APPLICATION_JSON).content("{\"name\":\"Mug\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Mug"));
        mvc.perform(get("/api/listings/search").param("tag", "drinkware"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(2));
        mvc.perform(get("/api/listings/by-owner/1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].ownerId").value(1));
    }

    @Test
    void missingInputAndServiceErrors() throws Exception {
        when(listings.findByOwnerId(99L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));
        when(profiles.create(new SellerProfileCreateRequest("Clay", "clay@example.test", null, null)))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT));

        mvc.perform(get("/api/listings/search")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/profiles/search").param("tag", "unknown"))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
        mvc.perform(get("/api/listings/by-owner/99")).andExpect(status().isNotFound());
        mvc.perform(post("/api/profiles").contentType(APPLICATION_JSON)
                        .content("{\"shopName\":\"Clay\",\"email\":\"clay@example.test\"}"))
                .andExpect(status().isConflict());
    }
}
