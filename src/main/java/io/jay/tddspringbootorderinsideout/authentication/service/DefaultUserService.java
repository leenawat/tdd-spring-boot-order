package io.jay.tddspringbootorderinsideout.authentication.service;

import io.jay.tddspringbootorderinsideout.authentication.domain.User;
import io.jay.tddspringbootorderinsideout.share.domain.NameValueList;
import io.jay.tddspringbootorderinsideout.authentication.store.UserStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DefaultUserService implements UserService, UserDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(DefaultUserService.class);
    
    private final UserStore userStore;

    public DefaultUserService(UserStore userStore) {
        this.userStore = userStore;
    }

    @Override
    public List<User> getAll() {
        return userStore.getAllUsers();
    }

    @Override
    public User get(String id) {
        return userStore.getUser(id);
    }

    @Override
    public User add(User user) {
        return userStore.addUser(user);
    }

    @Override
    public User update(String id, NameValueList nameValueList) {
        User user = userStore.getUser(id);
        user.setValues(nameValueList);
        return userStore.updateUser(user);
    }

    @Override
    public void delete(String id) {
        // TODO: refactor
        userStore.getUser(id);
        userStore.deleteUser(id);
    }

    @Override
    @Transactional(readOnly = true)
    public User loadUserByUsername(String email) throws UsernameNotFoundException {
        logger.debug("loadUserByUsername: Attempting to load user by email: {}", email);
        try {
            User user = userStore.getUserByEmail(email);
            logger.debug("loadUserByUsername: Successfully loaded user: {}, orders count: {}",
                user.getEmail(), user.getOrders().size());
            return user;
        } catch (Exception e) {
            logger.error("loadUserByUsername: Failed to load user by email: {}. Exception: {}",
                email, e.getClass().getSimpleName(), e);
            throw new UsernameNotFoundException(e.getMessage());
        }
    }

    @Override
    public User findByEmail(String email) {
        return userStore.getUserByEmail(email);
    }
}
