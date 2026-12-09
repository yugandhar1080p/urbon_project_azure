
package com.ttw.urbon.entity;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Document(collection = "worktype")
public class WorkType {

    @Id
    private String id;

    @NotBlank(message = "WorkType name is required")
    private String name;

    private Instant insertedOnTime;

    private Instant updatedOnTime;
}
