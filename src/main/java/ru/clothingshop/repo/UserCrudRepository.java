package ru.clothingshop.repo;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import ru.clothingshop.entities.User;

@Repository
public interface UserCrudRepository extends CrudRepository<User, String>{
    User getUserByEmail(String email);
}
