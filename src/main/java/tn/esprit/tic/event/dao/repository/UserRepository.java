package tn.esprit.tic.event.dao.repository;

import tn.esprit.tic.event.dao.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.tic.event.dao.entity.enums.Role;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmail(String email);

    List<User> findByArchived(Boolean archived);

    List<User> findByRole(Role role);

    boolean existsByEmail(String email);
}
