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

    @PostMapping("/save")
    public User saveUser(@RequestBody User user) {
        return userService.saveUser(user);
    }

    @GetMapping("/get/{id}")
    public User getUserById(@PathVariable String id) {
        return userService.getUserById(id);
    }

    @GetMapping("/getall")
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @PutMapping("/update")
    public User updateAndReturnUser(@RequestBody User user) {
        return userService.updateAndReturnUser(user);
    }
    @PutMapping("/update2")
    public String updateUser(@RequestBody User user) {
        return userService.updateUser(user);
    }

    @DeleteMapping("/delete/{id}")
    public User deleteAndReturnUser(@PathVariable String id) {
        return userService.deleteAndReturnUser(id);
    }
    
    @DeleteMapping("/delete2/{id}")
    public String deleteUser(@PathVariable String id) {
        return userService.deleteUser(id);
    }
}