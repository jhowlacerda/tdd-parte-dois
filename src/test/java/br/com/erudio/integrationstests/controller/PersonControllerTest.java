package br.com.erudio.integrationstests.controller;

import br.com.erudio.config.TestConfigs;
import br.com.erudio.integrationstests.testcontainers.AbstractIntegrationTest;
import br.com.erudio.model.Person;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
class PersonControllerTest extends AbstractIntegrationTest {
    private static RequestSpecification specification;
    private static ObjectMapper objectMapper;
    private static Person person;

    @BeforeAll
    public static void setup() {
        objectMapper = new ObjectMapper();
        objectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

        specification = new RequestSpecBuilder()
                .setBasePath("/person")
                .setPort(TestConfigs.SERVER_PORT)
                .addFilter(new RequestLoggingFilter(LogDetail.ALL))
                .addFilter(new ResponseLoggingFilter(LogDetail.ALL))
                .build();

        person = new Person("Leandro",
                "Costa",
                "leandro@erudio.com.br",
                "Uberlândia - Minas Gerais - Brasil",
                "Male");
    }


    @Test
    @Order(1)
    void integrationtTestGivenPersonObject_when_CreateOnePerson_ShouldReturnAPersonObject() throws JsonProcessingException {

        var content = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .body(person)
                .when()
                    .post()
                .then()
                    .statusCode(200)
                        .extract()
                            .body()
                                .asString();

        Person createdPerson = objectMapper.readValue(content, Person.class);

        person = createdPerson;
        assertNotNull(createdPerson);
        assertNotNull(createdPerson.getId());
        assertNotNull(createdPerson.getEmail());
        assertNotNull(createdPerson.getFirstName());
        assertNotNull(createdPerson.getLastName());
        assertNotNull(createdPerson.getAddress());
        assertNotNull(createdPerson.getGender());

        assertTrue(createdPerson.getId() > 0);
        assertEquals("leandro@erudio.com.br", createdPerson.getEmail());
        assertEquals("Leandro", createdPerson.getFirstName());
        assertEquals("Costa", createdPerson.getLastName());
        assertEquals("Uberlândia - Minas Gerais - Brasil", createdPerson.getAddress());
        assertEquals("Male", createdPerson.getGender());
    }

    @Test
    @Order(2)
    void integrationtTestGivenPersonObject_when_UpdateOnePerson_ShouldReturnUpdatedPersonObject() throws JsonProcessingException {

        person.setFirstName("Leonardo");
        person.setEmail("leonardo@erudio.com.br");
        var content = given().spec(specification)
                    .contentType(TestConfigs.CONTENT_TYPE_JSON)
                    .body(person)
                .when()
                    .put()
                .then()
                .statusCode(200)
                    .extract()
                        .body()
                            .asString();

        Person updatedPerson = objectMapper.readValue(content, Person.class);

        person = updatedPerson;
        assertNotNull(updatedPerson);
        assertNotNull(updatedPerson.getId());
        assertNotNull(updatedPerson.getEmail());
        assertNotNull(updatedPerson.getFirstName());
        assertNotNull(updatedPerson.getLastName());
        assertNotNull(updatedPerson.getAddress());
        assertNotNull(updatedPerson.getGender());

        assertTrue(updatedPerson.getId() > 0);
        assertEquals("leonardo@erudio.com.br", updatedPerson.getEmail());
        assertEquals("Leonardo", updatedPerson.getFirstName());
        assertEquals("Costa", updatedPerson.getLastName());
        assertEquals("Uberlândia - Minas Gerais - Brasil", updatedPerson.getAddress());
        assertEquals("Male", updatedPerson.getGender());
    }

    @Test
    @Order(3)
    void integrationtTestGivenPersonObject_when_findById_ShouldReturnPersonObject() throws JsonProcessingException {

        var content = given().spec(specification)
                    .pathParams("id", person.getId())
                .when()
                    .get("{id}")
                .then()
                    .statusCode(200)
                .       extract()
                            .body()
                                .asString();

        Person foundPerson = objectMapper.readValue(content, Person.class);

        assertNotNull(foundPerson);
        assertNotNull(foundPerson.getId());
        assertNotNull(foundPerson.getEmail());
        assertNotNull(foundPerson.getFirstName());
        assertNotNull(foundPerson.getLastName());
        assertNotNull(foundPerson.getAddress());
        assertNotNull(foundPerson.getGender());

        assertTrue(foundPerson.getId() > 0);
        assertEquals("leonardo@erudio.com.br", foundPerson.getEmail());
        assertEquals("Leonardo", foundPerson.getFirstName());
        assertEquals("Costa", foundPerson.getLastName());
        assertEquals("Uberlândia - Minas Gerais - Brasil", foundPerson.getAddress());
        assertEquals("Male", foundPerson.getGender());
    }

    @Test
    @Order(4)
    void integrationtTestGivenPersonObject_when_findAll_ShouldReturnPersonsList() throws JsonProcessingException {

        var anotherPerson = new Person("Geovanna",
                "Lacerda",
                "geovanna@erudio.com.br",
                "Uberlândia - Minas Gerais - Brasil",
                "Female");

        given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .body(anotherPerson)
                .when()
                    .post()
                        .then()
                            .statusCode(200);
        var content = given().spec(specification)
                .when()
                    .get()
                .then()
                    .statusCode(200)
                .extract()
                .body()
                .asString();

        Person[] myArray = objectMapper.readValue(content, Person[].class);
        List<Person> people = Arrays.asList(myArray);

        Person foundPerson1 = people.get(0);
        assertNotNull(foundPerson1);
        assertNotNull(foundPerson1.getId());
        assertNotNull(foundPerson1.getEmail());
        assertNotNull(foundPerson1.getFirstName());
        assertNotNull(foundPerson1.getLastName());
        assertNotNull(foundPerson1.getAddress());
        assertNotNull(foundPerson1.getGender());

        assertTrue(foundPerson1.getId() > 0);
        assertEquals("leonardo@erudio.com.br", foundPerson1.getEmail());
        assertEquals("Leonardo", foundPerson1.getFirstName());
        assertEquals("Costa", foundPerson1.getLastName());
        assertEquals("Uberlândia - Minas Gerais - Brasil", foundPerson1.getAddress());
        assertEquals("Male", foundPerson1.getGender());

        Person foundPerson2 = people.get(1);
        assertNotNull(foundPerson2);
        assertNotNull(foundPerson2.getId());
        assertNotNull(foundPerson2.getEmail());
        assertNotNull(foundPerson2.getFirstName());
        assertNotNull(foundPerson2.getLastName());
        assertNotNull(foundPerson2.getAddress());
        assertNotNull(foundPerson2.getGender());

        assertTrue(foundPerson2.getId() > 0);
        assertEquals("geovanna@erudio.com.br", foundPerson2.getEmail());
        assertEquals("Geovanna", foundPerson2.getFirstName());
        assertEquals("Lacerda", foundPerson2.getLastName());
        assertEquals("Uberlândia - Minas Gerais - Brasil", foundPerson2.getAddress());
        assertEquals("Female", foundPerson2.getGender());
    }

    @Test
    @Order(5)
    void integrationtTestGivenPersonObject_when_delete_ShouldReturnNoContent() {

        given().spec(specification)
                    .pathParams("id", person.getId())
                .when()
                    .delete("{id}")
                .then()
                    .statusCode(204);
    }

}