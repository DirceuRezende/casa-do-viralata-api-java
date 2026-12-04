package br.com.dirceurezende.template.user.infrastructure.adapter.in.web;

import org.junit.jupiter.api.Test;
import br.com.dirceurezende.template.PostgresIntegrationTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** CRUD via HTTP -> use case -> Postgres. Autorização fina fica em SecurityTest; aqui o chamador é ADMIN. */
@WithMockUser(roles = "ADMIN")
class UserControllerTest extends PostgresIntegrationTest {

    private ResultActions rename(String id, String name) throws Exception {
        return mvc.perform(put("/api/users/" + id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"%s\"}".formatted(name)));
    }

    // ---- GET /{id}
    @Test
    void getByIdFoundNotFoundAndMalformed() throws Exception {
        var id = persistUser("get@example.com");
        mvc.perform(get("/api/users/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
        mvc.perform(get("/api/users/" + UUID.randomUUID())).andExpect(status().isNotFound());
        mvc.perform(get("/api/users/not-a-uuid")).andExpect(status().isBadRequest());
    }

    // ---- GET list
    @Test
    void listIsPaginated() throws Exception {
        persistUser("l1@example.com");
        persistUser("l2@example.com");
        persistUser("l3@example.com");

        mvc.perform(get("/api/users?page=1&size=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.total").value(3));
    }

    @Test
    void listUsesDefaults() throws Exception {
        mvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20));
    }

    @Test
    void listRejectsInvalidPaging() throws Exception {
        mvc.perform(get("/api/users?page=-1")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/users?size=0")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/users?size=101")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/users?page=abc")).andExpect(status().isBadRequest());
    }

    // ---- PUT
    @Test
    void putRenamesTrimmed() throws Exception {
        var id = persistUser("put@example.com");
        rename(id, "  Bia ").andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Bia"));
        mvc.perform(get("/api/users/" + id)).andExpect(jsonPath("$.name").value("Bia"));
    }

    @Test
    void putNotFoundAndBlankName() throws Exception {
        rename(UUID.randomUUID().toString(), "Bia").andExpect(status().isNotFound());
        var id = persistUser("put2@example.com");
        rename(id, " ").andExpect(status().isBadRequest());
    }

    // ---- rotas removidas
    @Test
    void removedUserAndWelcomeEndpointsAreRejected() throws Exception {
        var id = persistUser("removed@example.com");
        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ana\",\"email\":\"ana@example.com\",\"password\":\"secret123\"}"))
                .andExpect(status().isMethodNotAllowed());
        mvc.perform(delete("/api/users/" + id)).andExpect(status().isMethodNotAllowed());
        mvc.perform(post("/api/users/" + id + "/welcome")).andExpect(status().isNotFound());
    }
}
