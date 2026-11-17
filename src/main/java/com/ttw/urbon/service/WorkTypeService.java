package com.ttw.urbon.service;

import java.util.List;

import com.ttw.urbon.entity.WorkType;

public interface WorkTypeService {

    WorkType createWorkType(WorkType workType);

    WorkType updateWorkType(String id, WorkType workType);

    WorkType getWorkTypeById(String id);

    List<WorkType> getAllWorkTypes();

    String deleteWorkType(String id);
}