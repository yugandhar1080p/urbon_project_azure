package com.ttw.urbon.dto;

import java.time.ZonedDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkTypeResponse {

    private String id;
    private String name;
    private ZonedDateTime insertedOnTime;
    private ZonedDateTime updatedOnTime;
}