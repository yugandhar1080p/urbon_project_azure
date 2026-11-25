package com.ttw.urbon.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.ttw.urbon.entity.User;
import com.ttw.urbon.service.UserService;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;
    /**
     * Creates a new user by accepting user details from the request body.
     *
     * @param user the User object containing the user details
     * @return the saved User object
     */
    @PostMapping("/save")
    public User saveUser(@RequestBody User user) {
        return userService.saveUser(user);
    }
    /**
     * Retrieves a user based on the specified user ID.
     *
     * @param id the unique ID of the user to be retrieved
     * @return the User object associated with the given ID
     */
    @GetMapping("/get/{id}")
    public User getUserById(@PathVariable String id) {
        return userService.getUserById(id);
    }
    /**
     * Retrieves all users available in the database.
     *
     * @return a list of all User objects
     */
    @GetMapping("/getall")
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }
    /**
     * Updates an existing user's details and returns the updated User object.
     *
     * @param user the User object containing the ID and updated details
     * @return the updated User object
     */
    @PutMapping("/update")
    public User updateAndReturnUser(@RequestBody User user) {
        return userService.updateAndReturnUser(user);
    }
    /**
     * Updates an existing user's details without returning the updated User object.
     *
     * @param user the User object containing the ID and updated details
     * @return a success message after updating the user
     */
    @PutMapping("/update2")
    public String updateUser(@RequestBody User user) {
        return userService.updateUser(user);
    }
    /**
     * Deletes an existing user based on the specified ID and returns the list of remaining users.
     *
     * @param id the unique ID of the user to be deleted
     * @return the list of remaining users after deletion
     */
    @DeleteMapping("/delete/{id}")
    public List<User> deleteUserAndGetRemainingUsers(@PathVariable String id) {
        return userService.deleteUserAndGetRemainingUsers(id);
    }
    /**
     * Deletes an existing user based on the specified ID without returning the deleted User object.
     *
     * @param id the unique ID of the user to be deleted
     * @return a success message after deleting the user
     */
    @DeleteMapping("/delete2/{id}")
    public String deleteUser(@PathVariable String id) {
        return userService.deleteUser(id);
    }
}