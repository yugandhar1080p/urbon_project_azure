package com.ttw.urbon.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ttw.urbon.constants.UserConstants;
import com.ttw.urbon.entity.User;
import com.ttw.urbon.service.UserService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/user")
public class UserController {
	
	@Autowired
    private UserService userService;
    /**
     * Creates a new user by accepting user details from the request body.
     */
    @PostMapping("/save")
    public ResponseEntity<User> saveUser(@Valid @RequestBody User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.saveUser(user));
    }
    /**
     * Retrieves a user based on the specified user ID.
     */
    @GetMapping("/get/{id}")
    public ResponseEntity<User> getUserById(@PathVariable String id) {
    	return ResponseEntity.ok(userService.getUserById(id));
    }
    /**
     * Retrieves all users available in the database.
     */
    @GetMapping("/getall")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }
    /**
     * Updates an existing user's details and returns the updated User object.
     */
    @PutMapping("/update")
    public ResponseEntity<User> updateAndReturnUser(@Valid @RequestBody User user) {
        return ResponseEntity.ok(userService.updateAndReturnUser(user));
    }
    /**
     * Updates an existing user's details without returning the updated User object.
     */
    @PutMapping("/update2")
    public ResponseEntity<String> updateUser(@Valid @RequestBody User user) {
        return ResponseEntity.ok(userService.updateUser(user));
    }
    /**
     * Deletes an existing user based on the specified ID and returns the list of remaining users.
     */
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<List<User>> deleteUserAndGetRemainingUsers(@PathVariable String id) {
        return ResponseEntity.ok(userService.deleteUserAndGetRemainingUsers(id));
    }
    /**
     * Deletes an existing user based on the specified ID without returning the deleted User object.
     */
    @DeleteMapping("/delete2/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable String id) {
        return ResponseEntity.ok(userService.deleteUser(id));
    }
    
    @PostMapping(UserConstants.SEND_LOGIN_MAIL_API)
    public ResponseEntity<String> sendLoginMail(@Email @NotBlank @RequestParam String email) {
        return ResponseEntity.ok(userService.sendLoginMail(email));
    }
}