package com.example.employee;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
public class EmployeeControllerTest {
    @Autowired // inject the MockMvc instance
    private MockMvc mockMvc;
    @Autowired
        private EmployeeController controller;

    @BeforeEach
    public void setup(){
        controller.clear();
    }

    @Test
    void should_return_created_employee_when_post() throws Exception {
        String requestBody = """
                {
                  "name": "John Smith",
                  "age": 32,
                  "gender": "Male",
                  "gender": "Male",
                  "salary": 5000.0
                }
                """;
       MockHttpServletRequestBuilder request = post("/employees")
               .contentType(MediaType.APPLICATION_JSON)
               .content(requestBody);

        mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("John Smith"))
                .andExpect(jsonPath("$.age").value(32))
                .andExpect(jsonPath("$.gender").value("Male"))
                .andExpect(jsonPath("$.salary").value(5000.0));
    }

    @Test
    void should_return_employee_when_get_employee_with_id_exist() throws Exception{
        Employee employee = new Employee(null,"John Smith",32,"Male",5000.0);
        Employee expect = controller.create(employee);
        MockHttpServletRequestBuilder request = get("/employees/"+ expect.id())
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(expect.id()))
                .andExpect(jsonPath("$.name").value(expect.name()))
                .andExpect(jsonPath("$.age").value(expect.age()))
                .andExpect(jsonPath("$.gender").value(expect.gender()))
                .andExpect(jsonPath("$.salary").value(expect.salary()));

    }

    //return males when list by  gender
    @Test
    void should_return_males_when_list_by_gender() throws Exception{
        Employee expect = controller.create(new Employee(null, "John Smith", 32, "Male", 5000.0));
        controller.create(new Employee(null,"Lily",22,"Female",5000.0));
        MockHttpServletRequestBuilder request = get("/employees?gender=male")
                .contentType(MediaType.APPLICATION_JSON);
        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(expect.id()))
                .andExpect(jsonPath("$[0].name").value(expect.name()))
                .andExpect(jsonPath("$[0].age").value(expect.age()))
                .andExpect(jsonPath("$[0].gender").value(expect.gender()))
                .andExpect(jsonPath("$[0].salary").value(expect.salary()));

    }

    //GET employee list
    @Test
    void should_return_employee_list() throws Exception{
        Employee expect = controller.create(new Employee(null, "John Smith", 32, "Male", 5000.0));
        controller.create(new Employee(null,"Lily",22,"Female",5000.0));
        MockHttpServletRequestBuilder request = get("/employees")
                .contentType(MediaType.APPLICATION_JSON);
        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(expect.id()))
                .andExpect(jsonPath("$[0].name").value(expect.name()))
                .andExpect(jsonPath("$[0].age").value(expect.age()))
                .andExpect(jsonPath("$[0].gender").value(expect.gender()))
                .andExpect(jsonPath("$[0].salary").value(expect.salary()));
    }

    //update an employee age and salary
    @Test
    void should_update_employee_age_and_salary() throws Exception{
        Employee expect = controller.create(new Employee(null, "John Smith", 32, "Male", 5000.0));
        MockHttpServletRequestBuilder request = put("/employees/{id}", expect.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"age\": 33, \"salary\": 6000.0}");
        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(expect.id()))
                .andExpect(jsonPath("$.age").value(33))
                .andExpect(jsonPath("$.salary").value(6000.0));
    }

    //delete an employee
    @Test
    void should_delete_employee() throws Exception{
        Employee expect = controller.create(new Employee(null, "John Smith", 32, "Male", 5000.0));
        mockMvc.perform(delete("/employees/{id}", expect.id()))
                .andExpect(status().isOk());
    }
        //Page query,page equals 1,size equals 5
    @Test
    void should_query_employee_page() throws Exception{
        mockMvc.perform(get("/employees?page=1&size=5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("John Smith"))
                .andExpect(jsonPath("$.content[0].age").value(32))
                .andExpect(jsonPath("$.content[0].gender").value("Male"))
                .andExpect(jsonPath("$.content[0].salary").value(5000.0));
    }
}
