package com.ttw.urbon.entity;


import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Document(collection = "work")
public class Work {
	
	@Id
	private String id;
	
	@NotBlank(message = "work name is mandatory")
	private String name;
	private Instant insertedOnTime;
    private Instant updatedOnTime;
    @Transient
    private String insertedOnTimeZone;
    @Transient
    private String updatedOnTimeZone;
}
