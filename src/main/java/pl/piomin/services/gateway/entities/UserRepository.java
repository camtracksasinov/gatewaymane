package pl.piomin.services.gateway.entities;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Integer> {
	@Query("from  User u  where u.lls =:lls and u.enabled = true")
	Optional<User> findByUserToken(@Param("lls") final String token);
}