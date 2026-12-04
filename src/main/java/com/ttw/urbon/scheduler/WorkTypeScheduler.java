package com.ttw.urbon.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.ttw.urbon.service.WorkTypeService;

import com.ttw.urbon.constants.WorkTypeConstants;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class WorkTypeScheduler {

    private final WorkTypeService workTypeService;

    @Scheduled(fixedRate = WorkTypeConstants.SCHEDULER_INTERVAL)
    public void runWorkTypeScheduler() {
        workTypeService.cleanupOldWorkTypes();
    }
}