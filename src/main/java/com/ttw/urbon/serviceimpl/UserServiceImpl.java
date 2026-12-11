package com.ttw.urbon.serviceimpl;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.mongodb.client.result.UpdateResult;
import com.ttw.urbon.constants.UserConstants;
import com.ttw.urbon.entity.User;
import com.ttw.urbon.repository.UserRepository;
import com.ttw.urbon.service.UserEmailService;
import com.ttw.urbon.service.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
	
	private final JavaMailSender javaMailSender;
	private final UserRepository userRepository;
	private final MongoTemplate mongoTemplate;
	private final UserEmailService userEmailService;
	
	@Value("${spring.mail.username}")
	private String senderEmail;

	/** Creates a new user. */
	@Override
	public User saveUser(User user) {

	    log.info("Started saveUser for mobile number {}",
	            user != null ? user.getMobileNumber() : null);

	    try {
	        if (user == null) {
	            throw new IllegalArgumentException(
	                    UserConstants.USER_OBJECT_NULL);
	        }

	        User savedUser = userRepository.save(user);

	        if (savedUser == null) {
	            throw new RuntimeException(
	                    UserConstants.FAILED_TO_SAVE_USER);
	        }

	        log.info("User saved successfully with id {} mobile number {}",
	                savedUser.getId(), savedUser.getMobileNumber());

	        userEmailService.sendRegistrationMail(
	                savedUser.getId(),
	                savedUser.getFullName(),
	                savedUser.getMobileNumber(),
	                savedUser.getEmail());

	        return savedUser;

	    } catch (RuntimeException exception) {
	        log.error("Exception while saving user mobile number {} : {}",
	                user != null ? user.getMobileNumber() : null,
	                exception.getMessage(), exception);
	        throw exception;
	    }
	}

	/** Retrieves a user from the MongoDB database using the specified user ID. */
	@Override
	public User getUserById(String id) {
		try {
			log.info("Started getUserById, id {}", id);
			if (id == null || id.trim().isEmpty()) {
				throw new RuntimeException(UserConstants.ID_MANDATORY);
			}
			return userRepository.findById(id).map(user -> {
				log.info("User found with id {}", user.getId());
				return user;
			}).orElseThrow(() -> new RuntimeException(UserConstants.USER_NOT_FOUND + id));
		} catch (Exception ex) {
			log.error("Exception while fetching user id {} : {}", id, ex.getMessage(), ex);
			throw ex;
		}
	}

	/** Retrieves all users from the MongoDB database.*/
	@Override
	public List<User> getAllUsers() {
		try {
			log.info("Started getAllUsers");
			List<User> userList = userRepository.findAll();
			if (userList == null || userList.isEmpty()) {
				log.info("No users found");
				return Collections.emptyList();
			}
			log.info("Total users fetched {}", userList.size());
			return userList;
		} catch (Exception ex) {
			log.error("Exception while fetching users : {}", ex.getMessage(), ex);
			throw ex;
		}
	}

	/**
	 * Updates an existing user's details in MongoDB and returns the updated User object.
	 * Uses MongoTemplate findAndModify operation to retrieve the updated document. 
	 */
	@Override
	public User updateAndReturnUser(User user) {
		try {
			log.info("Started updateAndReturnUser mobile number {}", user.getMobileNumber());
			if (user.getId() == null || user.getId().trim().isEmpty()) {
				throw new RuntimeException(UserConstants.ID_MANDATORY);
			}
			Query query = new Query(Criteria.where(UserConstants.ID).is(user.getId()));
			Update update = new Update().set(UserConstants.FULL_NAME, user.getFullName())
					.set(UserConstants.MOBILE_NUMBER, user.getMobileNumber()).set(UserConstants.EMAIL, user.getEmail());
			FindAndModifyOptions options = new FindAndModifyOptions().returnNew(true);
			User updatedUser = mongoTemplate.findAndModify(query, update, options, User.class);
			if (updatedUser == null) {
				throw new RuntimeException(UserConstants.USER_NOT_FOUND + user.getId());
			}
			log.info("User updated successfully with id {}", updatedUser.getId());
			return updatedUser;
		} catch (Exception ex) {
			log.error("Exception while updating user mobile number {} : {}", user.getMobileNumber(), ex.getMessage(), ex);
			throw ex;
		}
	}

	/**
	 * Updates an existing user's details in MongoDB without returning the updated User object. 
	 * Uses MongoTemplate updateFirst operation to update the matching document.
	 */
	@Override
	public String updateUser(User user) {
		try {
			log.info("Started updateUser mobile number {}", user.getMobileNumber());
			if (user.getId() == null || user.getId().trim().isEmpty()) {
				throw new RuntimeException(UserConstants.ID_MANDATORY);
			}
			Query query = new Query(Criteria.where(UserConstants.ID).is(user.getId()));
			Update update = new Update().set(UserConstants.FULL_NAME, user.getFullName())
					.set(UserConstants.MOBILE_NUMBER, user.getMobileNumber()).set(UserConstants.EMAIL, user.getEmail());
			UpdateResult result = mongoTemplate.updateFirst(query, update, User.class);
			if (result.getMatchedCount() == 0) {
				throw new RuntimeException(UserConstants.USER_NOT_FOUND + user.getId());
			}
			log.info("User updated successfully with id {}", user.getId());
			return UserConstants.UPDATED_SUCCESSFULLY;
		} catch (Exception ex) {
			log.error("Exception while updating user mobile number {} : {}", user.getMobileNumber(), ex.getMessage(), ex);
			throw ex;
		}
	}

	/** Deletes an existing user from MongoDB and returns the list of remaining users. */
	@Override
	public List<User> deleteUserAndGetRemainingUsers(String id) {
		try {
			log.info("Started deleteUserAndGetRemainingUsers, id {}", id);
			if (id == null || id.trim().isEmpty()) {
				throw new RuntimeException(UserConstants.ID_MANDATORY);
			}
			userRepository.deleteById(id);
			List<User> remainingUsers = userRepository.findAll();
			log.info("Remaining users count {}", remainingUsers.size());
			return remainingUsers;
		} catch (Exception ex) {
			log.error("Exception while deleting user with id {} : {}", id, ex.getMessage(), ex);
			throw ex;
		}
	}

	/** Deletes an existing user from MongoDB without returning the deleted user details.	 */
	@Override
	public String deleteUser(String id) {
		try {
			log.info("Started deleteUser, id {}", id);
			if (id == null || id.trim().isEmpty()) {
				throw new RuntimeException(UserConstants.ID_MANDATORY);
			}
			userRepository.deleteById(id);
			log.info("User deleted successfully id {}", id);
			return UserConstants.DELETED_SUCCESSFULLY;
		} catch (Exception ex) {
			log.error("Exception while deleting user with id {} : {}", id, ex.getMessage(), ex);
			throw ex;
		}
	}
	
	@Override
	public String sendLoginMail(String email) {

		log.info("Started sending login email to: {}", email);

	    try {
	        if (!StringUtils.hasText(email)) {
	            throw new IllegalArgumentException(
	                    UserConstants.EMAIL_REQUIRED);
	        }

	        SimpleMailMessage message = new SimpleMailMessage();

	        message.setFrom(senderEmail);
	        message.setTo(email.trim());
	        message.setSubject(UserConstants.EMAIL_SUBJECT);
	        message.setText(UserConstants.EMAIL_BODY);

	        javaMailSender.send(message);

	        log.info("Login email sent successfully to: {}", email);

	        return UserConstants.EMAIL_SENT_SUCCESSFULLY;

	    } catch (RuntimeException exception) {

	    	log.error("Exception while sending login email to {} : {}",
	                email, exception.getMessage(), exception);

	        throw exception;
	    }
	}
}