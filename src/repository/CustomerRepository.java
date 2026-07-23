package repository;

import model.Person;
import java.util.List;

/**
 * Repository interface for managing Customer and generic User profiles in the database.
 */
public interface CustomerRepository {
    Person findById(int id);
    Person findByEmail(String email);
    boolean save(Person person);
    boolean update(Person person);
    boolean delete(int id);
    List<Person> findAll();
}
