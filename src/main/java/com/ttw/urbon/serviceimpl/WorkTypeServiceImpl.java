package com.ttw.urbon.serviceimpl;

import java.util.Collections;
import java.util.List;

import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.util.CollectionUtils;

import com.ttw.urbon.constants.WorkTypeConstants;
import com.ttw.urbon.entity.WorkType;
import com.ttw.urbon.repository.WorkTypeRepository;
import com.ttw.urbon.service.WorkTypeService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkTypeServiceImpl implements WorkTypeService {

    

	            
	private final WorkTypeRepository workTypeRepository;
    private final MongoTemplate mongoTemplate;

    // Creates a new WorkType record
    @Override
    public WorkType createWorkType(WorkType workType) {
    	
    	log.info("Creating WorkType with name: {}",
                workType != null ? workType.getName() : null);
    	
        try {
        	
        	if (workType == null) {
        	    throw new IllegalArgumentException(
        	            WorkTypeConstants.WORK_TYPE_REQUIRED);
        	}
        	
        	if (!StringUtils.hasText(workType.getName())) {
        	    throw new IllegalArgumentException(
        	            WorkTypeConstants.NAME_IS_REQUIRED);
        	}
            
            WorkType savedWorkType = workTypeRepository.save(workType);

            log.info("WorkType saved successfully with id: {}", savedWorkType.getId());

            return savedWorkType;

        } 
        catch (Exception e) {
            log.error("Error while creating WorkType with name: {}. Error: {}",
                    (workType != null ? workType.getName() : null),
                    e.getMessage(), e);
            throw e;
        }
    }

    //Updates an existing WorkType record
    @Override
    public WorkType updateWorkType(WorkType workType) {
    	
    	 log.info("Updating WorkType with id: {}",
    	            workType != null ? workType.getId() : null);
    	 
        String id = (workType != null) ? workType.getId() : null;

        try {
            // Validate WorkType
            if (workType == null) {
                throw new IllegalArgumentException(WorkTypeConstants.WORK_TYPE_REQUIRED);
            }

            // Validate WorkType ID
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException(WorkTypeConstants.ID_REQUIRED);
            }

            // Validate WorkType name
            if (!StringUtils.hasText(workType.getName())) {
               throw new IllegalArgumentException(WorkTypeConstants.NAME_IS_REQUIRED);
            }

            // Create MongoDB query
            Query query = new Query(
                    Criteria.where(WorkTypeConstants.ID_FIELD).is(id));

            // Set updated name
            Update update = new Update()
                    .set(WorkTypeConstants.NAME_FIELD, workType.getName());

            // Update record in one database operation
            WorkType updatedWorkType = mongoTemplate.findAndModify(
                    query,
                    update,
                    FindAndModifyOptions.options().returnNew(true),
                    WorkType.class
            );

            // Check record availability
            if (updatedWorkType == null) {
                throw new RuntimeException(WorkTypeConstants.WORK_TYPE_NOT_FOUND + id);
            }

            log.info("WorkType updated successfully with id: {}", updatedWorkType.getId());

            return updatedWorkType;

        } 
        catch (Exception e) {
            log.error("Error while updating WorkType with id: {}. Error: {}",
                    id, e.getMessage(), e);
            throw e;
        }
    }
    
 // Retrieves one WorkType record using its ID
    @Override
    public WorkType getWorkTypeById(String id) {

        log.info("Fetching WorkType with id: {}", id);

        try {

            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException(WorkTypeConstants.ID_REQUIRED);
            }

            WorkType workType = workTypeRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException(WorkTypeConstants.WORK_TYPE_NOT_FOUND + id));

            log.info("WorkType fetched successfully with id: {}", id);

            return workType;

        } 
        catch (Exception e) {
            log.error("Error while fetching WorkType with id: {}. Error: {}",
                    id, e.getMessage(), e);
            throw e;
        }
    }

 // Retrieves all WorkType records
    @Override
    public List<WorkType> getAllWorkTypes() {

        log.info("Fetching all WorkTypes");

        try {

            List<WorkType> workTypes = workTypeRepository.findAll();
            
            if (CollectionUtils.isEmpty(workTypes)) {
                log.info("No WorkTypes found");
                return Collections.emptyList();
            }
            
            log.info("Total WorkTypes fetched: {}", workTypes.size());

            return workTypes;

        } catch (Exception e) {

            log.error("Error while fetching WorkTypes: {}", e.getMessage(), e);

            throw e;
        }
    }

    // Delete WorkType record using its ID
    @Override
    public String deleteWorkType(String id) {
        log.info("Deleting WorkType with id: {}", id);

        try {
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException(
                        WorkTypeConstants.ID_REQUIRED);
            }

            Query query = new Query(
                    Criteria.where(WorkTypeConstants.ID_FIELD).is(id));

            mongoTemplate.remove(query, WorkType.class);

            log.info("WorkType deleted successfully with id: {}", id);

            return WorkTypeConstants.DELETED_SUCCESSFULLY;

        } catch (Exception e) {
            log.error("Error while deleting WorkType with id: {}. Error: {}",
                    id, e.getMessage(), e);
            throw e;
        }
    }

     // Deletes a WorkType record and returns the remaining records
    @Override
    public List<WorkType> deleteWorkTypeAndGetRemaining(String id) {

        log.info("Deleting WorkType with id: {}", id);

        try {
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException(WorkTypeConstants.ID_REQUIRED);
            }

            workTypeRepository.deleteById(id);

            List<WorkType> remainingWorkTypes =
                    workTypeRepository.findAll();
            
            if (CollectionUtils.isEmpty(remainingWorkTypes)) {
                log.info("WorkType deleted successfully. No remaining records");
                return Collections.emptyList();
            }

            log.info("WorkType deleted successfully. Remaining records: {}",
                    remainingWorkTypes.size());

            return remainingWorkTypes;

        } catch (Exception e) {
            log.error("Error while deleting WorkType with id: {}. Error: {}",
                    id, e.getMessage(), e);
            throw e;
        }
    }
 // searchWorkTypesByName and Returns complete WorkType objects
    @Override
    public List<WorkType> searchWorkTypesByName(String name) {

        log.info("Searching work types by name: {}", name);

        try {

            if (!StringUtils.hasText(name)) {
                log.info("Work type search name is null or empty");
                return Collections.emptyList();
            }

            List<WorkType> workTypes =
                    workTypeRepository.findByNameContainingIgnoreCase(name.trim());

            if (CollectionUtils.isEmpty(workTypes)) {
                log.info("No work types found for search name: {}", name);
                return Collections.emptyList();
            }

            return workTypes;

        } catch (Exception exception) {

            log.error("Error occurred while searching work types by name: {}", name, exception);
            throw exception;
        }
    }
    
 // searchWorkTypesByName and Returns only WorkType names
    @Override
    public List<String> searchByNameAndReturnNames(String name) {

        log.info("Searching WorkType names by name: {}", name);

        try {

            if (!StringUtils.hasText(name)) {
                log.info("WorkType search name is null or empty");
                return Collections.emptyList();
            }

            List<WorkType> workTypes =
                    workTypeRepository.findByNameContainingIgnoreCase(name.trim());

            if (CollectionUtils.isEmpty(workTypes)) {
                log.info("No WorkType names found for search name: {}", name);
                return Collections.emptyList();
            }

            return workTypes.stream()
                    .filter(workType -> workType != null)
                    .map(WorkType::getName)
                    .filter(StringUtils::hasText)
                    .toList();

        } catch (Exception exception) {

            log.error("Error occurred while searching WorkType names: {}", name, exception);
            throw exception;
        }
    }
        
}