package br.com.erudio.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import br.com.erudio.integrationstests.testcontainers.AbstractIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import br.com.erudio.model.Person;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PersonRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private PersonRepository repository;

    private Person person0;

    @BeforeEach
    public void setup() {
        person0 = new Person("Leandro",
                "Costa",
                "leandro@erudio.com.br",
                "Uberlândia - Minas Gerais - Brasil",
                "Male");
    }
    
    @DisplayName("JUnit test for Given Person Object when Save then Return Saved Person")
    @Test
    void testGivenPersonObject_whenSave_thenReturnSavedPerson() {
        
        // When / Act
        Person savedPerson = repository.save(person0);
        
        // Then / Assert
        assertNotNull(savedPerson);
        assertTrue(savedPerson.getId() > 0);
    }

    @DisplayName("JUnit test for Given Person Object when Save then Return Saved List")
    @Test
    void testGivenPersonList_whenFindAll_thenReturnSavedPersonList() {

        // Given / Arrange
        Person person1 = new Person("Leonardo",
                "Costa",
                "leonardo@erudio.com.br",
                "Uberlândia - Minas Gerais - Brasil", "Male");

        repository.save(person0);
        repository.save(person1);

        // When / Act
        List<Person> personList = repository.findAll();

        // Then / Assert
        assertNotNull(personList);
        assertEquals(2, personList.size());
    }

    @DisplayName("JUnit test for Given Person Object when Find By ID then Return Saved Object")
    @Test
    void testGivenPersonObject_whenFindById_thenReturnSavedPersonObject() {

        // When / Act
        repository.save(person0);

        Person savedPerson = repository.findById(person0.getId()).get();

        // Then / Assert
        assertNotNull(savedPerson);
        assertEquals(person0.getId(), savedPerson.getId());
    }

    @DisplayName("JUnit test for Given Person Object when Find By Email then Return Saved Object")
    @Test
    void testGivenPersonObject_whenFindByEmail_thenReturnSavedPersonObject() {

        // When / Act
        repository.save(person0);

        Person savedPerson = repository.findByEmail(person0.getEmail()).get();

        // Then / Assert
        assertNotNull(savedPerson);
        assertEquals(person0.getId(), savedPerson.getId());
    }

    @DisplayName("JUnit test for Given Person Object when Update Person then Return Update Object")
    @Test
    void testGivenPersonObject_whenUpdatePerson_thenReturnUpdatePersonObject() {

        repository.save(person0);

        // When / Act

        Person savedPerson = repository.findById(person0.getId()).get();
        savedPerson.setFirstName("Leonardo");
        savedPerson.setEmail("leonardo@erudio.com.br");

        Person updatedPerson = repository.save(savedPerson);

        // Then / Assert
        assertNotNull(updatedPerson);
        assertEquals("Leonardo", updatedPerson.getFirstName());
        assertEquals("leonardo@erudio.com.br", updatedPerson.getEmail());
    }

    @Test
    void testGivenPersonObject_whenDeletePerson_thenRemovePersonObject() {

        repository.save(person0);

        // When / Act

        repository.deleteById(person0.getId());

        Optional<Person> personOptional = repository.findById(person0.getId());


        // Then / Assert
        assertTrue(personOptional.isEmpty());
    }

    @Test
    void testGivenFirstNameAndLastName_whenFindJpql_thenRemovePersonObject() {

        repository.save(person0);

        String firstName = "Leandro";
        String lastName = "Costa";

        // When / Act
        Person savedPerson = repository.findByJPQL(firstName, lastName);


        // Then / Assert
        assertNotNull(savedPerson);
        assertEquals(firstName, savedPerson.getFirstName());
        assertEquals(lastName, savedPerson.getLastName());
    }

    @Test
    void testGivenFirstNameAndLastName_whenFindJpqlNamedParameters_thenRemovePersonObject() {
        var a = 0;
        repository.save(person0);

        String firstName = "Leandro";
        String lastName = "Costa";

        // When / Act
        Person savedPerson = repository.findByJPQLNamedParameters(firstName, lastName);


        // Then / Assert
        assertNotNull(savedPerson);
        assertEquals(firstName, savedPerson.getFirstName());
        assertEquals(lastName, savedPerson.getLastName());
    }
    @Test
    void testGivenFirstNameAndLastName_whenFindJpqlNative_thenRemovePersonObject() {

        repository.save(person0);

        String firstName = "Leandro";
        String lastName = "Costa";

        // When / Act
        Person savedPerson = repository.findByNativeSql(firstName, lastName);


        // Then / Assert
        assertNotNull(savedPerson);
        assertEquals(firstName, savedPerson.getFirstName());
        assertEquals(lastName, savedPerson.getLastName());
    }

    @Test
    void testGivenFirstNameAndLastName_whenFindJpqlNativeWithNamedParameted_thenRemovePersonObject() {

        repository.save(person0);

        String firstName = "Leandro";
        String lastName = "Costa";

        // When / Act
        Person savedPerson = repository.findByNativeSqlWithNamedParameted(firstName, lastName);


        // Then / Assert
        assertNotNull(savedPerson);
        assertEquals(firstName, savedPerson.getFirstName());
        assertEquals(lastName, savedPerson.getLastName());
    }
}
