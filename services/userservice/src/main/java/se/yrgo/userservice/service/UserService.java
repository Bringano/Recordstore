package se.yrgo.userservice.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import se.yrgo.userservice.domain.Role;
import se.yrgo.userservice.domain.User;
import se.yrgo.userservice.exception.InvalidCredentialsException;
import se.yrgo.userservice.exception.InvalidPasswordException;
import se.yrgo.userservice.exception.UserAlreadyExistsException;
import se.yrgo.userservice.exception.UserNotFoundException;
import se.yrgo.userservice.repository.RoleRepository;
import se.yrgo.userservice.repository.UserRepository;

import java.util.List;
import java.util.Optional;

/**
 * Business logic for registering, logging in and managing users.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registers a new user with the CUSTOMER role. The password is hashed before it is saved.
     *
     * @param email    the user's email
     * @param password the password in plain text
     * @param username the user's username
     * @return the saved user
     * @throws UserAlreadyExistsException if the email or username is already in use
     * @throws InvalidPasswordException   if the password is missing or shorter than 7 characters
     */
    public User register(String email, String password, String username) throws UserAlreadyExistsException, InvalidPasswordException {
        if (password == null || password.length() < 7) {
            throw new InvalidPasswordException();
        }

        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException("Email already in use");
        }
        if (userRepository.existsByUsername(username)) {
            throw new UserAlreadyExistsException("Username already taken");
        }

        Role customerRole = roleRepository.findByName("CUSTOMER");

        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setUsername(username);
        user.setRole(customerRole);

        return userRepository.save(user);
    }

    /**
     * Checks that the email and password belong to a registered user.
     *
     * @param email    the user's email
     * @param password the password in plain text
     * @return the user
     * @throws InvalidCredentialsException if the email or password is wrong
     */
    public User login(String email, String password) throws InvalidCredentialsException {
        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new InvalidCredentialsException();
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        return user;
    }

    /**
     * Returns all users.
     *
     * @return a list of all users
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Returns the user with the given id.
     *
     * @param id the user's id
     * @return the user
     * @throws UserNotFoundException if no user has that id
     */
    public User getUserById(Long id) throws UserNotFoundException {
        Optional<User> user = userRepository.findById(id);

        if (user.isEmpty()) {
            throw new UserNotFoundException();
        }

        return user.get();
    }

    /**
     * Changes the username of the user with the given id.
     *
     * @param id       the user's id
     * @param username the new username
     * @return the updated user
     * @throws UserNotFoundException      if no user has that id
     * @throws UserAlreadyExistsException if the username is already taken
     */
    public User updateUsername(Long id, String username) throws UserNotFoundException, UserAlreadyExistsException {
        User user = getUserById(id);

        if (userRepository.existsByUsername(username)) {
            throw new UserAlreadyExistsException("Username already taken");
        }

        user.setUsername(username);
        return userRepository.save(user);
    }

    /**
     * Deletes the user with the given id.
     *
     * @param id the user's id
     * @throws UserNotFoundException if no user has that id
     */
    public void deleteUser(Long id) throws UserNotFoundException {
        User user = getUserById(id);

        userRepository.delete(user);
    }
}