package com.ttw.urbon.serviceimpl;

import java.util.List;

import org.springframework.stereotype.Service;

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

    @Override
    public WorkType createWorkType(WorkType workType) {

        log.info("Creating WorkType");

        try {

            if (workType == null || workType.getName() == null
                    || workType.getName().isBlank()) {
                throw new IllegalArgumentException("WorkType name is required");
            }

            WorkType savedWorkType = workTypeRepository.save(workType);

            log.info("WorkType saved successfully with id: {}", savedWorkType.getId());

            return savedWorkType;

        } catch (Exception e) {

            log.error("Error while creating WorkType: {}", e.getMessage(), e);

            throw e;
        }
    }

    @Override
    public WorkType updateWorkType(String id, WorkType workType) {

        log.info("Updating WorkType with id: {}", id);

        try {

            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException("WorkType id is required");
            }

            if (workType == null || workType.getName() == null
                    || workType.getName().isBlank()) {
                throw new IllegalArgumentException("WorkType name is required");
            }

            WorkType existingWorkType = workTypeRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("WorkType not found with id: " + id));

            existingWorkType.setName(workType.getName());

            WorkType updatedWorkType = workTypeRepository.save(existingWorkType);

            log.info("WorkType updated successfully with id: {}", updatedWorkType.getId());

            return updatedWorkType;

        } catch (Exception e) {

            log.error("Error while updating WorkType: {}", e.getMessage(), e);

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

        } catch (Exception e) {

            log.error("Error while fetching WorkType: {}", e.getMessage(), e);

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

            WorkType existingWorkType = workTypeRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("WorkType not found with id: " + id));

            workTypeRepository.deleteById(id);

            log.info("WorkType deleted successfully with id: {}", id);

            return "WorkType deleted successfully";

        } catch (Exception e) {

            log.error("Error while deleting WorkType: {}", e.getMessage(), e);

            throw e;
        }
    }
}