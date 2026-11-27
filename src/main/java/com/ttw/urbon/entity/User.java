	package com.ttw.urbon.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
@Document(collection = "users")
public class User {
	@Id
	private String id;
	
	@NotBlank(message = "fullName cannot be empty")
	private String fullName;
	
	@NotBlank(message = "Mobile number cannot be empty")
	@Pattern(
		    regexp = "^[0-9]{10}$",
		    message = "Mobile number must contain exactly 10 digits")
	private String mobileNumber;
	
	@Email(message = "Invalid email format")
	private String email;
}
