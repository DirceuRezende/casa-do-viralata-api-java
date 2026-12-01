package br.com.dirceurezende.template.animal.infrastructure.adapter.in.web;

import br.com.dirceurezende.template.PostgresIntegrationTest;
import br.com.dirceurezende.template.RecordingAnimalPhotoStorage;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AnimalIntegrationTest extends PostgresIntegrationTest {

    @Autowired
    RecordingAnimalPhotoStorage photoStorage;

    @BeforeEach
    void resetStorageSpy() {
        photoStorage.clearDeletedKeys();
    }

    @Test
    void anonymousAndNonAdminCannotAccessBackofficeEndpoints() throws Exception {
        var user = signup("user-animal@example.com");

        mvc.perform(get("/api/admin/animals")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/admin/animals/photos/presign")
                        .header("Authorization", user.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contentType\":\"image/jpeg\",\"contentLength\":1024}"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/animals")
                        .header("Authorization", user.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void fullBackofficeAndPublicQuintalLifecycle() throws Exception {
        var admin = admin("admin-animal@example.com");

        // 1. Presign upload for 2 photos
        String key1 = presign(admin, "image/jpeg");
        String key2 = presign(admin, "image/png");

        // 2. Create Paçoca (available, featured) and Thor (available, athletic temperament, not good with kids)
        String pacocaId = createAnimal(admin, """
                {
                  "name": "Paçoca",
                  "species": "dog",
                  "size": "medium",
                  "ageGroup": "puppy",
                  "ageLabel": "6 meses",
                  "sex": "male",
                  "weightKg": 8.5,
                  "neutered": true,
                  "vaccinated": true,
                  "dewormed": true,
                  "goodWithKids": true,
                  "goodWithPets": true,
                  "temperament": ["Brincalhão", "Curioso"],
                  "shortBio": "Filhotão orelhudo cheio de energia boa.",
                  "story": "Encontrado próximo à estrada em Ferraz.",
                  "location": "Ferraz de Vasconcelos, SP",
                  "featured": true,
                  "status": "available",
                  "photos": [
                    { "objectKey": "%s", "alt": "Paçoca foto 1" },
                    { "objectKey": "%s", "alt": "Paçoca foto 2" }
                  ],
                  "rescuedAt": "2026-08-20"
                }
                """.formatted(key1, key2));

        String key3 = presign(admin, "image/webp");
        String thorId = createAnimal(admin, """
                {
                  "name": "Thor",
                  "species": "dog",
                  "size": "large",
                  "ageGroup": "adult",
                  "ageLabel": "3 anos",
                  "sex": "male",
                  "weightKg": 26.0,
                  "neutered": false,
                  "vaccinated": true,
                  "dewormed": true,
                  "goodWithKids": false,
                  "goodWithPets": true,
                  "temperament": ["Atlético", "Protetor gentil"],
                  "shortBio": "Grandão manchado que ama caminhadas.",
                  "story": "Chegou ao abrigo cheio de energia.",
                  "location": "Guarulhos, SP",
                  "featured": false,
                  "status": "available",
                  "photos": [
                    { "objectKey": "%s", "alt": "Thor foto 1" }
                  ],
                  "rescuedAt": "2026-05-29"
                }
                """.formatted(key3));

        // 3. Public Quintal filters: accent-insensitive search on name ("pacoca") & temperament ("atletico")
        mvc.perform(get("/api/animals").param("q", "pacoca"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.items[0].slug").value("pacoca"))
                .andExpect(jsonPath("$.items[0].photos", hasSize(2)));

        mvc.perform(get("/api/animals").param("q", "atletico"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.items[0].slug").value("thor"));

        // Boolean filters (neutered=true & goodWithKids=true -> only Paçoca)
        mvc.perform(get("/api/animals")
                        .param("neutered", "true")
                        .param("goodWithKids", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.items[0].id").value(pacocaId));

        // Pagination
        mvc.perform(get("/api/animals").param("page", "0").param("pageSize", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.total").value(2));

        // Featured returns only featured available
        mvc.perform(get("/api/animals/featured").param("limit", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].slug").value("pacoca"));

        // 4. Update Paçoca removing key1 -> storage cleans up key1, keeps slug stable
        mvc.perform(put("/api/admin/animals/" + pacocaId)
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Paçoca Feliz",
                                  "species": "dog",
                                  "size": "medium",
                                  "ageGroup": "puppy",
                                  "ageLabel": "7 meses",
                                  "sex": "male",
                                  "weightKg": 9.2,
                                  "neutered": true,
                                  "vaccinated": true,
                                  "dewormed": true,
                                  "goodWithKids": true,
                                  "goodWithPets": true,
                                  "temperament": ["Brincalhão", "Carinhoso"],
                                  "shortBio": "Filhotão orelhudo atualizado.",
                                  "story": "História atualizada.",
                                  "location": "Guarulhos, SP",
                                  "featured": true,
                                  "status": "available",
                                  "photos": [
                                    { "objectKey": "%s", "alt": "Paçoca foto 2 capa" }
                                  ],
                                  "rescuedAt": "2026-08-20"
                                }
                                """.formatted(key2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("pacoca"))
                .andExpect(jsonPath("$.photos", hasSize(1)));

        assertThat(photoStorage.deletedKeys()).containsExactly(key1);
        photoStorage.clearDeletedKeys();

        // 5. Mark Paçoca as adopted -> leaves public list & featured, but direct slug lookup still works
        mvc.perform(patch("/api/admin/animals/" + pacocaId + "/status")
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"adopted\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("adopted"))
                .andExpect(jsonPath("$.featured").value(false));

        mvc.perform(get("/api/animals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.items[0].id").value(thorId));

        mvc.perform(get("/api/animals/pacoca"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("adopted"));

        // Admin list sees both
        mvc.perform(get("/api/admin/animals").header("Authorization", admin.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.items[*].slug", hasItem("pacoca")));

        // 6. Hard delete cleans DB and remaining object keys in storage
        mvc.perform(delete("/api/admin/animals/" + pacocaId).header("Authorization", admin.bearer()))
                .andExpect(status().isNoContent());

        assertThat(photoStorage.deletedKeys()).containsExactly(key2);
        mvc.perform(get("/api/animals/pacoca")).andExpect(status().isNotFound());
    }

    private String presign(Session admin, String contentType) throws Exception {
        var body = mvc.perform(post("/api/admin/animals/photos/presign")
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contentType\":\"%s\",\"contentLength\":2048}".formatted(contentType)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.objectKey");
    }

    private String createAnimal(Session admin, String json) throws Exception {
        var res = mvc.perform(post("/api/admin/animals")
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/admin/animals/")))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(res, "$.id");
    }
}
