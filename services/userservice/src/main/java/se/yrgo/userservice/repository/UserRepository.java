package se.yrgo.userservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.userservice.domain.User;

/**
 * Database access for users.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Checks if a user with the given email exists.
     *
     * @param email the email to check
     * @return {@code true} if the email is in use
     */
    boolean existsByEmail(String email);

    /**
     * Checks if a user with the given username exists.
     *
     * @param username the username to check
     * @return {@code true} if the username is in use
     */
    boolean existsByUsername(String username);

    /**
     * Finds a user by email.
     *
     * @param email the user's email
     * @return the user, or {@code null} if it does not exist
     */
    User findByEmail(String email);

}
