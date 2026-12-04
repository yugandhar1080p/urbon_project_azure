package com.ttw.urbon.serviceimpl;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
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
        
        try {
        	
        	if (workType == null) {
        	    throw new IllegalArgumentException(
        	            WorkTypeConstants.WORK_TYPE_REQUIRED);
        	}
        	
            if (workType == null || workType.getName() == null
                    || workType.getName().isBlank()) {
                throw new IllegalArgumentException(WorkTypeConstants.NAME_IS_REQUIRED );
            }
            
            log.info("Creating WorkType with name: {}", workType.getName());
            
         // Set timestamps
            workType.setInsertedOnTime(Instant.now());
            workType.setUpdatedOnTime(Instant.now());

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

        String id = (workType != null) ? workType.getId() : null;

        log.info("Updating WorkType with id: {}", id);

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
            if (workType.getName() == null || workType.getName().isBlank()) {
               throw new IllegalArgumentException(WorkTypeConstants.NAME_IS_REQUIRED);
            }

            // Create MongoDB query
            Query query = new Query(
                    Criteria.where(WorkTypeConstants.ID_FIELD).is(id));

            // Set updated name
            Update update = new Update()
                    .set(WorkTypeConstants.NAME_FIELD, workType.getName())
                    .set(WorkTypeConstants.UPDATED_ON_TIME_FIELD, Instant.now());;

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
                throw new IllegalArgumentException(WorkTypeConstants.ID_REQUIRED);
            }

            long deletedCount = workTypeRepository.deleteWorkTypeById(id);

            if (deletedCount == 0) {
                throw new RuntimeException(WorkTypeConstants.WORK_TYPE_NOT_FOUND + id);
            }

            log.info("WorkType deleted successfully with id: {}", id);
            return WorkTypeConstants.DELETED_SUCCESSFULLY;

        } 
        catch (Exception e) {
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

            log.info("WorkType deleted successfully. Remaining records: {}",
                    remainingWorkTypes.size());

            return remainingWorkTypes;

        } catch (Exception e) {
            log.error("Error while deleting WorkType with id: {}. Error: {}",
                    id, e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public void cleanupOldWorkTypes() {
    	log.info("Starting WorkType cleanup scheduler");

        try {
            List<WorkType> workTypes = workTypeRepository.findAll();
            
            if (CollectionUtils.isEmpty(workTypes)) {
            	log.info("No WorkType records found");
                return;
            }
            
            workTypes.sort(Comparator.comparing(
                    WorkType::getInsertedOnTime,
                    Comparator.nullsFirst(Comparator.naturalOrder())));

            if (workTypes.size() > WorkTypeConstants.MAX_WORK_TYPES) {

                int deleteCount = workTypes.size()
                        - WorkTypeConstants.MAX_WORK_TYPES;

                List<WorkType> oldWorkTypes =
                        workTypes.subList(0, deleteCount);

                workTypeRepository.deleteAll(oldWorkTypes);

                log.info("Deleted {} old WorkType records",
                        deleteCount);
            } else {
            	log.info("WorkType count is {}. No deletion required",
                        workTypes.size());
            }

        } catch (Exception exception) {
        	log.error("Error while cleaning old WorkType records: {}",
                    exception.getMessage(), exception);
        }
    }
}