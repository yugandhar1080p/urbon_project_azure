package com.ttw.urbon.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import com.ttw.urbon.entity.WorkType;
import java.util.List;


@Repository
public interface WorkTypeRepository extends MongoRepository<WorkType, String> {
	
	 @Query(value = "{ '_id': ?0 }", delete = true)
	    long deleteWorkTypeById(String id);
	 
}