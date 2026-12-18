package com.example.bookservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class BookServiceApplicationTests {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateBorrowWithFallbackAndReturn409WhenEmpty() throws Exception {
        mockMvc.perform(post("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Clean Code\",\"author\":\"Robert Martin\",\"stock\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));

        // Pricing service is down in test -> Resilience4j fallback returns price=0.0
        mockMvc.perform(post("/api/books/1/borrow"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stockLeft").value(0))
                .andExpect(jsonPath("$.price").value(0.0));

        // Stock is 0 -> returns 409 Conflict
        mockMvc.perform(post("/api/books/1/borrow"))
                .andExpect(status().isConflict());
    }
}
