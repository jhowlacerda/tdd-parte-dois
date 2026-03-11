package br.com.erudio.controllers;

import br.com.erudio.exceptions.ResourceNotFoundException;
import br.com.erudio.model.Person;
import br.com.erudio.services.PersonServices;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.hamcrest.CoreMatchers.is;
import static org.mockito.BDDMockito.willDoNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest
public class PersonControllerTest {


    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PersonServices service;

    private Person person0;

    @BeforeEach
    public void setup() {
        person0 = new Person("Leandro",
                "Costa",
                "leandro@erudio.com.br",
                "Uberlândia - Minas Gerais - Brasil",
                "Male");
    }

    @Test
    void testGivenPersonObject_whenCreatePerson_ThenReturnSavedPerson() throws Exception {
    	// Given / Arrange
        given(service.create(any(Person.class))).willAnswer(invocation -> invocation.getArgument(0));
    	// When / Act
        ResultActions response = mockMvc.perform(post("/person")
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(objectMapper.writeValueAsString(person0)));

    	// Then / Assert
        response.andDo(print()).
                andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName", is(person0.getFirstName())))
                .andExpect(jsonPath("$.lastName", is(person0.getLastName())))
                .andExpect(jsonPath("$.email", is(person0.getEmail())));
    }

    @Test
    void testGivenListOfPersons_whenFindAllPersons_ThenReturnPersonList() throws Exception {
        // Given / Arrange
        List<Person> persons = new ArrayList<>();
        persons.add(person0);
        persons.add(new Person("Jonatha",
                "Lacerda",
                "leandro@erudio.com.br",
                "Uberlândia - Minas Gerais - Brasil",
                "Male")
    );

        given(service.findAll()).willReturn(persons);
        given(service.create(any(Person.class))).willAnswer(invocation -> invocation.getArgument(0));
        // When / Act
        ResultActions response = mockMvc.perform(get("/person"));

        // Then / Assert
        response.andDo(print()).
                andExpect(status().isOk())
                .andExpect(jsonPath("$.size()", is(persons.size())));
    }

    @Test
    void testGivenPersonId_whenFindById_ThenReturnPersonObject() throws Exception {
        // Given / Arrange
        long personId = 1L;
        given(service.findById(personId)).willReturn(person0);
        // When / Act
        ResultActions response = mockMvc.perform(get("/person/{id}", personId));

        // Then / Assert
        response.andDo(print()).
                andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName", is(person0.getFirstName())))
                .andExpect(jsonPath("$.lastName", is(person0.getLastName())))
                .andExpect(jsonPath("$.email", is(person0.getEmail())));
    }

    @Test
    void testGivenInvalidPersonId_whenFindById_ThenReturnNotFound() throws Exception {
        // Given / Arrange
        long personId = 1L;
        given(service.findById(personId)).willThrow(ResourceNotFoundException.class);
        // When / Act
        ResultActions response = mockMvc.perform(get("/person/{id}", personId));

        // Then / Assert
        response.andDo(print()).
                andExpect(status().isNotFound());
    }

    @Test
    void testGivenUpdatePersonId_whenUpdate_ThenReturnUpdatedPersonObject() throws Exception {
        // Given / Arrange
        long personId = 1L;
        given(service.findById(personId)).willReturn(person0);
        given(service.update(any(Person.class))).willAnswer(invocation -> invocation.getArgument(0));

        // When / Act
        Person updatedPerson = new Person("Jonatha",
                "Lacerda",
                "leandro@erudio.com.br",
                "Uberlândia - Minas Gerais - Brasil",
                "Male");

        ResultActions response = mockMvc.perform(put("/person")
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(objectMapper.writeValueAsString(updatedPerson)));

        // Then / Assert
        response.andDo(print()).
                andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName", is(updatedPerson.getFirstName())))
                .andExpect(jsonPath("$.lastName", is(updatedPerson.getLastName())))
                .andExpect(jsonPath("$.email", is(updatedPerson.getEmail())));
    }

    @Test
    void testGivenUnexistentPerson_WhenUpdate_thenReturnNotFound() throws JsonProcessingException, Exception {

        // Given / Arrange
        long personId = 1L;
        given(service.findById(personId)).willThrow(ResourceNotFoundException.class);
        given(service.update(any(Person.class)))
                .willAnswer((invocation) -> invocation.getArgument(1));

        // When / Act
        Person updatedPerson = new Person(
                "Leonardo",
                "Costa",
                "leonardo@erudio.com.br",
                "Uberlândia - Minas Gerais - Brasil",
                "Male");

        ResultActions response = mockMvc.perform(put("/person")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedPerson)));

        // Then / Assert
        response.
                andExpect(status().isNotFound())
                .andDo(print());
    }

    @Test
    void testGivenPersonId_WhenDelete_thenReturnNotContent() throws JsonProcessingException, Exception {

        // Given / Arrange
        long personId = 1L;

        willDoNothing().given(service).delete(personId);

        ResultActions response = mockMvc.perform(delete("/person/{id}", personId));

        // Then / Assert
        response.
                andExpect(status().isNoContent())
                .andDo(print());
    }
}