package com.ttw.urbon.service;

import java.util.List;

import com.ttw.urbon.entity.User;

public interface UserService {

    User saveUser(User user);
    
    User getUserById(String id);

    List<User> getAllUsers();

    String updateUser(User user);

    String deleteUser(String id);

	User updateAndReturnUser(User user);

	List<User> deleteUserAndGetRemainingUsers(String id);
	
	String sendLoginMail(String email);
}