package com.ttw.urbon.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import com.ttw.urbon.entity.WorkType;


@Repository
public interface WorkTypeRepository extends MongoRepository<WorkType, String> {
	
	 @Query(value = "{ '_id': ?0 }", delete = true)
	    long deleteWorkTypeById(String id);
	 
	 List<WorkType> findByNameContainingIgnoreCase(String name);
	 

}