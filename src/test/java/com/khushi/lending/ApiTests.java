package com.khushi.lending;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
        send(post("/api/profiles"), profile("not-an-email", "[]"))
                .andExpect(jsonPath("$.errors.email").exists()).andExpect(status().isBadRequest());
        mvc.perform(get("/api/profiles/search").param("tag", " ")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/listings/search")).andExpect(status().isBadRequest());
    }

    @Test
    void searchMatchesWholeTagsOnly() throws Exception {
        send(post("/api/profiles"), profile(randomEmail(), "[\"robotics\"]")).andExpect(status().isCreated());
        mvc.perform(get("/api/profiles/search").param("tag", "ROBOTICS"))
                .andExpect(jsonPath("$.content.length()").value(1));
        mvc.perform(get("/api/profiles/search").param("tag", "robot"))
                .andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    void patchKeepsMissingFieldsAndRejectsNull() throws Exception {
        int id = createProfile();
        send(patch("/api/profiles/" + id), "{\"description\":\"Updated\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Desk"))
                .andExpect(jsonPath("$.description").value("Updated"));
        send(patch("/api/profiles/" + id), "{}").andExpect(status().isOk());
        for (String field : new String[] {"name", "email", "description", "tags"}) {
            send(patch("/api/profiles/" + id), "{\"" + field + "\":null}")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors." + field).value("must not be null"));
        }
        send(patch("/api/profiles/" + id), "{\"name\":\"  \"}").andExpect(status().isBadRequest());
        send(patch("/api/profiles/" + id), "{\"tags\":[]}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tags.length()").value(0));
    }

    @Test
    void measuresTextAfterTrimming() throws Exception {
        int id = createProfile();
        send(patch("/api/profiles/" + id), "{\"name\":\"  a  \"}").andExpect(status().isBadRequest());
        send(patch("/api/profiles/" + id), "{\"name\":\"  AV  \"}").andExpect(jsonPath("$.name").value("AV"));
        send(patch("/api/profiles/" + id), "{\"name\":\"" + "a".repeat(101) + "\"}")
                .andExpect(status().isBadRequest());
        send(patch("/api/profiles/" + id), "{\"tags\":[\"" + "a".repeat(41) + "\"]}")
                .andExpect(status().isBadRequest());
        send(patch("/api/profiles/" + id), "{\"tags\":[null]}").andExpect(status().isBadRequest());
    }

    @Test
    void paginatesById() throws Exception {
        String tag = UUID.randomUUID().toString().substring(0, 20);
        for (int i = 0; i < 3; i++) {
            send(post("/api/profiles"), profile(randomEmail(), "[\"" + tag + "\"]")).andExpect(status().isCreated());
        }
        mvc.perform(get("/api/profiles/search").param("tag", tag).param("size", "2").param("page", "1"))
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(false))
                .andExpect(jsonPath("$.last").value(true));
        mvc.perform(get("/api/profiles/search").param("tag", "nothing").param("page", "3"))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void rejectsBadPageSizeAndIds() throws Exception {
        for (String url : new String[] {"/api/profiles?page=-1", "/api/listings?size=0", "/api/listings?size=101",
                "/api/listings?page=2147483647&size=100", "/api/profiles/0", "/api/profiles/abc",
                "/api/listings/by-owner/-1", "/api/profiles/search?tag=" + "a".repeat(41)}) {
            mvc.perform(get(url)).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.errors").isNotEmpty());
        }
        send(put("/api/listings/0"), "{\"name\":\"x\",\"description\":\"Camera kit\",\"tags\":[],\"ownerId\":1}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.id").exists())
                .andExpect(jsonPath("$.errors.name").exists());
        send(post("/api/listings"), listing(0)).andExpect(status().isBadRequest());
        send(patch("/api/listings/1"), "{\"ownerId\":1.5}").andExpect(status().isBadRequest());
    }

    @Test
    void reportsRequestErrorsInTheSameShape() throws Exception {
        send(post("/api/profiles"), "{\"name\":").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.path").value("/api/profiles"));
        mvc.perform(delete("/api/profiles")).andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405));
        mvc.perform(post("/api/profiles").contentType(MediaType.TEXT_PLAIN).content("hi"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415));
        mvc.perform(get("/api/nope")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errors").isEmpty());
    }

    @Test
    void managesListingsOfAnOwner() throws Exception {
        int owner = createProfile();
        int id = JsonPath.read(send(post("/api/listings"), listing(owner))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(), "$.id");

        mvc.perform(get("/api/listings/by-owner/" + owner)).andExpect(jsonPath("$.content[0].id").value(id));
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
