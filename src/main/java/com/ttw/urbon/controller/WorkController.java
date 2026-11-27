package com.ttw.urbon.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ttw.urbon.entity.Work;
import com.ttw.urbon.service.WorkService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/work")
public class WorkController {
	
	@Autowired
	private WorkService workService;
	
	@PostMapping("/save")
	public ResponseEntity<Work> createWork(@Valid @RequestBody Work work){
		return ResponseEntity.status(HttpStatus.CREATED).body(workService.createWork(work));
	}
	
	@GetMapping("/get/{id}")
	public ResponseEntity<Work> getWorkById(@PathVariable String id) {
		return ResponseEntity.ok(workService.getWorkById(id));
	}

	@GetMapping("/getall")
	public ResponseEntity<List<Work>> getAllWorks() {
		return ResponseEntity.ok(workService.getAllWorks());
	}

	@PutMapping("/update")
	public ResponseEntity<Work> updateAndReturnWork(@Valid @RequestBody Work work) {
		return ResponseEntity.ok(workService.updateAndReturnWork(work));
	}

	@PutMapping("/update2")
	public ResponseEntity<String> updateWork(@Valid @RequestBody Work work) {
		return ResponseEntity.ok(workService.updateWork(work));
	}

	@DeleteMapping("/delete/{id}")
	public ResponseEntity<List<Work>> deleteAndReturnRemainingWorks(@PathVariable String id) {
		return ResponseEntity.ok(workService.deleteAndReturnRemainingWorks(id));
	}

	@DeleteMapping("/delete2/{id}")
	public ResponseEntity<String> deleteWork(@PathVariable String id) {
		return ResponseEntity.ok(workService.deleteWork(id));
	}
}
