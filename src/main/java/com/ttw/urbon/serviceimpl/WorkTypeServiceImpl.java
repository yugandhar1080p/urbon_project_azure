package com.ttw.urbon.serviceimpl;

import java.util.List;

import org.springframework.stereotype.Service;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Update;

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

    @Override
    public WorkType createWorkType(WorkType workType) {
        
        try {
            if (workType == null || workType.getName() == null
                    || workType.getName().isBlank()) {
                throw new IllegalArgumentException("WorkType name is required");
            }
            
            log.info("Creating WorkType with name: {}", workType.getName());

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

    @Override
    public WorkType updateWorkType(WorkType workType) {

        String id = (workType != null) ? workType.getId() : null;

        log.info("Updating WorkType with id: {}", id);

        try {
            // Validate WorkType
            if (workType == null) {
                throw new IllegalArgumentException("WorkType is required");
            }

            // Validate WorkType ID
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException("WorkType id is required");
            }

            // Validate WorkType name
            if (workType.getName() == null || workType.getName().isBlank()) {
                throw new IllegalArgumentException("WorkType name is required");
            }

            // Create MongoDB query
            Query query = new Query(Criteria.where("_id").is(id));

            // Set updated name
            Update update = new Update()
                    .set("name", workType.getName());

            // Update record in one database operation
            WorkType updatedWorkType = mongoTemplate.findAndModify(
                    query,
                    update,
                    FindAndModifyOptions.options().returnNew(true),
                    WorkType.class
            );

            // Check record availability
            if (updatedWorkType == null) {
                throw new RuntimeException("WorkType not found with id: " + id);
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
    @Override
    public WorkType getWorkTypeById(String id) {

        log.info("Fetching WorkType with id: {}", id);

        try {

            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException("WorkType id is required");
            }

            WorkType workType = workTypeRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("WorkType not found with id: " + id));

            log.info("WorkType fetched successfully with id: {}", id);

            return workType;

        } 
        catch (Exception e) {
            log.error("Error while fetching WorkType with id: {}. Error: {}",
                    id, e.getMessage(), e);
            throw e;
        }
    }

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

    @Override
    public String deleteWorkType(String id) {
        log.info("Deleting WorkType with id: {}", id);
        try {
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException("WorkType id is required");
            }

            long deletedCount = workTypeRepository.deleteWorkTypeById(id);

            if (deletedCount == 0) {
                throw new RuntimeException("WorkType not found with id: " + id);
            }

            log.info("WorkType deleted successfully with id: {}", id);
            return "WorkType deleted successfully";

        } 
        catch (Exception e) {
            log.error("Error while deleting WorkType with id: {}. Error: {}",
                    id, e.getMessage(), e);
            throw e;
        }
    }

    private static final String WORKTYPE_ID_REQUIRED =
            "WorkType id is required";

    @Override
    public List<WorkType> deleteWorkTypeAndGetRemaining(String id) {

        log.info("Deleting WorkType with id: {}", id);

        try {
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException(WORKTYPE_ID_REQUIRED);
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
}