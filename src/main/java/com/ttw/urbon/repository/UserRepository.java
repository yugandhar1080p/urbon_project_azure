package com.ttw.urbon.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.ttw.urbon.entity.User;

public interface UserRepository extends MongoRepository<User, String> {
	
	long deleteUserById(String id);
}
