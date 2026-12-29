package com.khushi.lending;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
class ApiTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void createsProfileWithNormalizedEmailAndTags() throws Exception {
        send(post("/api/profiles"), profile("Desk@Example.TEST", "[\" Media \",\"media\"]"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("desk@example.test"))
                .andExpect(jsonPath("$.tags.length()").value(1))
                .andExpect(jsonPath("$.tags[0]").value("media"));
    }

    @Test
    void rejectsDuplicateEmailInAnyCase() throws Exception {
        send(post("/api/profiles"), profile("dup@example.test", "[\"a\"]")).andExpect(status().isCreated());
        send(post("/api/profiles"), profile("DUP@example.test", "[\"a\"]")).andExpect(status().isConflict());
    }

    @Test
    void rejectsInvalidInput() throws Exception {
        send(post("/api/profiles"), profile("not-an-email", "[]")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/profiles/search").param("tag", " ")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/listings/search")).andExpect(status().isBadRequest());
    }

    @Test
    void searchMatchesWholeTagsOnly() throws Exception {
        send(post("/api/profiles"), profile(randomEmail(), "[\"robotics\"]")).andExpect(status().isCreated());
        mvc.perform(get("/api/profiles/search").param("tag", "ROBOTICS"))
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/profiles/search").param("tag", "robot"))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void patchKeepsFieldsThatAreNullOrMissing() throws Exception {
        int id = createProfile();
        send(patch("/api/profiles/" + id), "{\"name\":null,\"description\":\"Updated\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Desk"))
                .andExpect(jsonPath("$.description").value("Updated"));
        send(patch("/api/profiles/" + id), "{\"name\":\"  \"}").andExpect(status().isBadRequest());
    }

    @Test
    void managesListingsOfAnOwner() throws Exception {
        int owner = createProfile();
        int id = JsonPath.read(send(post("/api/listings"), listing(owner))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(), "$.id");

        mvc.perform(get("/api/listings/by-owner/" + owner)).andExpect(jsonPath("$[0].id").value(id));
        send(put("/api/listings/" + id), listing(owner)).andExpect(status().isOk());
        send(patch("/api/listings/" + id), "{\"name\":\"Renamed\"}")
                .andExpect(jsonPath("$.name").value("Renamed"))
                .andExpect(jsonPath("$.ownerId").value(owner));
        send(patch("/api/listings/" + id), "{\"ownerId\":999999}").andExpect(status().isNotFound());
    }

    @Test
    void returnsNotFoundForMissingRecords() throws Exception {
        mvc.perform(get("/api/profiles/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/listings/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/listings/by-owner/999999")).andExpect(status().isNotFound());
        send(post("/api/listings"), listing(999999)).andExpect(status().isNotFound());
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String body) throws Exception {
        return mvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private int createProfile() throws Exception {
        String body = send(post("/api/profiles"), profile(randomEmail(), "[\"media\"]"))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private static String randomEmail() {
        return UUID.randomUUID() + "@example.test";
    }

    private static String profile(String email, String tags) {
        return """
                {"name":"Desk","email":"%s","description":"Equipment","tags":%s}
                """.formatted(email, tags);
    }

    private static String listing(int ownerId) {
        return """
                {"name":"Camera","description":"Camera kit","tags":["camera"],"ownerId":%d}
                """.formatted(ownerId);
    }
}
