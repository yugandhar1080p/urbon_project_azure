package com.ttw.urbon.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.ttw.urbon.entity.Work;

public interface WorkRepository extends MongoRepository<Work, String> {
	long deleteWorkById(String id);
}
