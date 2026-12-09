package com.ttw.urbon.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ttw.urbon.entity.Work;
import com.ttw.urbon.service.WorkService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/work")
@Validated
public class WorkController {
	
	@Autowired
	private WorkService workService;
	
	@PostMapping
	public ResponseEntity<Work> createWork(@Valid @RequestBody Work work){
		return ResponseEntity.status(HttpStatus.CREATED).body(workService.createWork(work));
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<Work> getWorkById(@PathVariable @NotBlank String id) {
		return ResponseEntity.ok(workService.getWorkById(id));
	}

	@GetMapping
	public ResponseEntity<List<Work>> getAllWorks() {
		return ResponseEntity.ok(workService.getAllWorks());
	}
	
	@GetMapping("/timezone")
	public ResponseEntity<List<Work>> getAllWorks(@RequestParam(required = true) String timeZone) {
	    return ResponseEntity.ok(workService.getAllWorks(timeZone));
	}

	@PutMapping
	public ResponseEntity<Work> updateAndReturnWork(@Valid @RequestBody Work work) {
		return ResponseEntity.ok(workService.updateAndReturnWork(work));
	}

	@PutMapping("/update")
	public ResponseEntity<String> updateWork(@Valid @RequestBody Work work) {
		return ResponseEntity.ok(workService.updateWork(work));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<List<Work>> deleteAndReturnRemainingWorks(@PathVariable @NotBlank String id) {
		return ResponseEntity.ok(workService.deleteAndReturnRemainingWorks(id));
	}

	@DeleteMapping("/delete/{id}")
	public ResponseEntity<String> deleteWork(@PathVariable @NotBlank String id) {
		return ResponseEntity.ok(workService.deleteWork(id));
	}
}
