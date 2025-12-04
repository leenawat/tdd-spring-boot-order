package io.jay.tddspringbootorderinsideout.authentication.store;

import io.jay.tddspringbootorderinsideout.authentication.domain.User;
import io.jay.tddspringbootorderinsideout.authentication.exception.NoSuchUserException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
public class UserJpaStore implements UserStore {

    private static final Logger logger = LoggerFactory.getLogger(UserJpaStore.class);
    
    private UserJpaRepository jpaRepository;

    public UserJpaStore(UserJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<User> getAllUsers() {
        return jpaRepository.findAll()
                .stream()
                .map(UserEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public User getUser(String id) {
        UserEntity userEntity = jpaRepository.findById(id).orElseThrow(
                () -> new NoSuchUserException("No such user for id " + id));
        return userEntity.toDomain();
    }

    @Override
    public User addUser(User user) {
        logger.info("UserJpaStore: Attempting to add user with email: {}", user.getEmail());
        try {
            UserEntity userEntity = new UserEntity(user);
            logger.info("UserJpaStore: Created UserEntity with email: {}, about to save to database", userEntity.getEmail());
            UserEntity savedEntity = jpaRepository.save(userEntity);
            logger.info("UserJpaStore: Successfully saved user with email: {}", savedEntity.getEmail());
            return savedEntity.toDomain();
        } catch (Exception e) {
            logger.error("UserJpaStore: Failed to save user with email: {}. Exception: {}", user.getEmail(), e.getClass().getSimpleName(), e);
            throw e;
        }
    }

    @Override
    public User updateUser(User user) {
        return jpaRepository.save(new UserEntity(user)).toDomain();
    }

    @Override
    public void deleteUser(String id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public User getUserByEmail(String email) {
        return jpaRepository.findByEmail(email).orElseThrow(() ->
                new RuntimeException("Invalid username or password")).toDomain();
    }
}
