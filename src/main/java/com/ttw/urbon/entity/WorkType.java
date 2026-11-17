package com.ttw.urbon.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document(collection  = "worktype")
public class WorkType {
	@Id
	private String id;
	private String name;
	
}
