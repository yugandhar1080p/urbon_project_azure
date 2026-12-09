package com.ttw.urbon.service;

import java.util.List;

import com.ttw.urbon.dto.WorkTypeResponse;
import com.ttw.urbon.entity.WorkType;

public interface WorkTypeService {

    WorkType createWorkType(WorkType workType);

    WorkType updateWorkType(WorkType workType);

    WorkType getWorkTypeById(String id);

    List<WorkType> getAllWorkTypes();

    String deleteWorkType(String id);

    List<WorkType> deleteWorkTypeAndGetRemaining(String id);
    
    void cleanupOldWorkTypes();

	List<WorkType> searchWorkTypesByName(String name);
	
	List<String> searchByNameAndReturnNames(String name);
	
	List<WorkTypeResponse> getAllWorkTypesByTimeZone(String timeZone);
}