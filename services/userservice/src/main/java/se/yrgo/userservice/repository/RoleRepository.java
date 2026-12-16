package se.yrgo.userservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.userservice.domain.Role;

import java.util.Optional;

/**
 * Database access for roles.
 */
public interface RoleRepository extends JpaRepository<Role, Long> {

    /**
     * Finds a role by its name.
     *
     * @param name the role name, for example ADMIN
     * @return the role, or {@code null} if it does not exist
     */
    Role findByName(String name);

}
