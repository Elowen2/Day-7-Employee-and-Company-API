package com.example.employee;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@AutoConfigureMockMvc
public class CompanyControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    // get companies list
    @Test
    void testGetCompanies() throws Exception {
        mockMvc.perform(get("/companies"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());
    }
    // get a specific company
    @Test
    void testGetCompany_Exists() throws Exception {
        // create a company
        Company company = new Company(null, "spring");
        mockMvc.perform(post("/companies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(company)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("spring"));

        // query the company
        mockMvc.perform(get("/companies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("spring"));
    }
    // get a specific company that does not exist
    @Test
    void testGetCompany_NotExists() throws Exception {
        mockMvc.perform(get("/companies/999"))
                .andExpect(status().isNotFound());
    }

    // get all companies by page
    @Test
    void testGetCompaniesByPage() throws Exception {
        mockMvc.perform(get("/companies?page=1&size=5"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());
    }
    // POST :create a new company
    @Test
    void testCreateCompany() throws Exception {
        Company company = new Company(null, "spring");
        mockMvc.perform(post("/companies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(company)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("spring"))
                .andExpect(jsonPath("$.id").isNumber());
    }
    // PUT: update an existing company
    @Test
    void testUpdateCompany() throws Exception {
        // create a new company
        Company createReq = new Company(null, "old");
        mockMvc.perform(post("/companies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isOk());

        // update the company
        Company updateReq = new Company(1L, "new");
        mockMvc.perform(put("/companies/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("new"));
    }
    // delete a company
    @Test
    void testDeleteCompany() throws Exception {
        // create a new company
        Company company = new Company(null, "toDelete");
        mockMvc.perform(post("/companies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(company)))
                .andExpect(status().isOk());

        // delete the company
        mockMvc.perform(delete("/companies/1"))
                .andExpect(status().isNoContent());

        // try to get the deleted company
        mockMvc.perform(get("/companies/1"))
                .andExpect(status().isNotFound());
    }
}

