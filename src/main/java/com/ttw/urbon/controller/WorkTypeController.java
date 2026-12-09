package com.ttw.urbon.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ttw.urbon.constants.WorkTypeConstants;
import com.ttw.urbon.dto.WorkTypeResponse;
import com.ttw.urbon.entity.WorkType;
import com.ttw.urbon.service.WorkTypeService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
@RestController
@RequestMapping("/api/worktypes")
@RequiredArgsConstructor
public class WorkTypeController {

    private final WorkTypeService workTypeService;

    @PostMapping
    public ResponseEntity<WorkType> createWorkType(@Valid @RequestBody WorkType workType) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workTypeService.createWorkType(workType));
    }

    @PutMapping
    public ResponseEntity<WorkType> updateWorkType(@Valid @RequestBody WorkType workType) {

        return ResponseEntity.ok(workTypeService.updateWorkType(workType));

    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkType> getWorkTypeById(@PathVariable String id) {
        return ResponseEntity.ok(workTypeService.getWorkTypeById(id));
    }

    @GetMapping
    public ResponseEntity<List<WorkType>> getAllWorkTypes() {
        return ResponseEntity.ok(workTypeService.getAllWorkTypes());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteWorkType(@PathVariable String id) {
        return ResponseEntity.ok(workTypeService.deleteWorkType(id));
    }
    
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<List<WorkType>> deleteWorkTypeAndGetRemaining(@PathVariable String id) {

        return ResponseEntity.ok(workTypeService.deleteWorkTypeAndGetRemaining(id));
    }
    
 
    @GetMapping(WorkTypeConstants.SEARCH_API)
    public ResponseEntity<List<WorkType>> searchWorkTypesByName(
            @RequestParam String name) {
        return ResponseEntity.ok(workTypeService.searchWorkTypesByName(name));
    }

    
    @GetMapping(WorkTypeConstants.SEARCH_NAME_API)
    public ResponseEntity<List<String>> searchByNameAndReturnNames(@RequestParam String name) {
        return ResponseEntity.ok(workTypeService.searchByNameAndReturnNames(name));
    }
    
    @GetMapping(WorkTypeConstants.GET_ALL_BY_TIME_ZONE_API)
    public ResponseEntity<List<WorkTypeResponse>> getAllWorkTypesByTimeZone(
            @RequestParam(WorkTypeConstants.TIME_ZONE_PARAM) String timeZone) {
        return ResponseEntity.ok(
                workTypeService.getAllWorkTypesByTimeZone(timeZone));
    }
}