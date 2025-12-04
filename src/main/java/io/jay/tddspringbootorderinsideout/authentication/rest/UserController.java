package io.jay.tddspringbootorderinsideout.authentication.rest;

import io.jay.tddspringbootorderinsideout.authentication.domain.User;
import io.jay.tddspringbootorderinsideout.authentication.service.UserService;
import io.jay.tddspringbootorderinsideout.share.domain.NameValueList;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class UserController {

    private UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userService.getAll();
    }

    @GetMapping("/users/{id}")
    public User getUser(@PathVariable String id) {
        return userService.get(id);
    }

    @PostMapping("/users")
    public User addUser(@RequestBody User user) {
        return userService.add(user);
    }

    @PatchMapping("/users/{id}")
    public User updateUser(@PathVariable String id, @RequestBody NameValueList nameValueList) {
        return userService.update(id, nameValueList);
    }

    @DeleteMapping("/users/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable String id) {
        userService.delete(id);
    }

    // Additional endpoints for "/api/user/" path
    @GetMapping(path = {"/api/user/", "/api/user", "/api/users"})
    public List<User> getAllUsersApi() {
        return userService.getAll();
    }

    @GetMapping("/api/user/{id}")
    public User getUserApi(@PathVariable String id) {
        return userService.get(id);
    }

    @PostMapping("/api/user/")
    public User addUserApi(@RequestBody User user) {
        return userService.add(user);
    }

    @PatchMapping("/api/user/{id}")
    public User updateUserApi(@PathVariable String id, @RequestBody NameValueList nameValueList) {
        return userService.update(id, nameValueList);
    }

    @DeleteMapping("/api/user/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUserApi(@PathVariable String id) {
        userService.delete(id);
    }

    // Get current authenticated user
    @GetMapping("/api/user/me")
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return userService.findByEmail(email);
    }

    // Additional endpoints for "/user" path
    @GetMapping("/user")
    public List<User> getAllUsersAlternative() {
        return userService.getAll();
    }

    @GetMapping("/user/{id}")
    public User getUserAlternative(@PathVariable String id) {
        return userService.get(id);
    }

    @PostMapping("/user")
    public User addUserAlternative(@RequestBody User user) {
        return userService.add(user);
    }

    @PatchMapping("/user/{id}")
    public User updateUserAlternative(@PathVariable String id, @RequestBody NameValueList nameValueList) {
        return userService.update(id, nameValueList);
    }

    @DeleteMapping("/user/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUserAlternative(@PathVariable String id) {
        userService.delete(id);
    }
}
