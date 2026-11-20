package com.ttw.urbon.serviceimpl;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import com.ttw.urbon.entity.User;
import com.ttw.urbon.repository.UserRepository;
import com.ttw.urbon.service.UserService;

@Service
public class UserServiceImpl implements UserService {

	private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

	@Autowired
	private UserRepository userRepository;
	@Autowired
	private MongoTemplate mongoTemplate;

	/**
	 * Validates the User object before performing user-related operations.
	 *
	 * @param user the User object to be validated
	 * @throws RuntimeException if the User object is null, full name is missing, or mobile number is missing
	 */
	private void validateUser(User user) {

		if (user == null) {
			throw new RuntimeException("User object is null");
		}

		if (user.getFullName() == null || user.getFullName().trim().isEmpty()) {
			throw new RuntimeException("Full Name is mandatory");
		}

		if (user.getMobileNumber() == null || user.getMobileNumber().trim().isEmpty()) {
			throw new RuntimeException("Mobile Number is mandatory");
		}
	}

	/**
	 * Saves a new user in the MongoDB database after validating the user details.
	 * Logs the save operation, database information, and success or failure details.
	 *
	 * @param user the User object containing the user details to be saved
	 * @return the saved User object with the generated ID
	 * @throws RuntimeException if validation fails or the user cannot be saved
	 */
	@Override
	public User saveUser(User user) {
		logger.info("Started saveUser");
		try {
			logger.info("Started saveUser mobile number {}", user.getMobileNumber());
			validateUser(user);
			return Optional.ofNullable(userRepository.save(user)).map(savedUser -> {
				logger.info("User saved successfully with id {} mobile number {}", savedUser.getId(),
						savedUser.getMobileNumber());
				return savedUser;
			}).orElseThrow(() -> new RuntimeException("Failed to save user"));
		} catch (Exception ex) {
			logger.error("Exception while saving user mobile number {} : {}", user.getMobileNumber(), ex.getMessage(),
					ex);
			throw ex;
		}
	}

	/**
	 * Retrieves a user from the MongoDB database using the specified user ID.
	 *
	 * @param id the unique ID of the user to be retrieved
	 * @return the User object if found
	 * @throws RuntimeException if the user ID is null, empty, or the user is not found
	 */
	@Override
	public User getUserById(String id) {

		try {
			logger.info("Started getUserById, id {}", id);
			if (id == null || id.trim().isEmpty()) {
				throw new RuntimeException("User Id is mandatory");
			}

			return userRepository.findById(id).map(user -> {
				logger.info("User found with id {}", user.getId());
				return user;
			}).orElseThrow(() -> new RuntimeException("User not found with Id : " + id));

		} catch (Exception ex) {
			logger.error("Exception while fetching user id {} : {}", id, ex.getMessage(), ex);
			throw ex;
		}
	}

	/**
	 * Retrieves all users from the MongoDB database.
	 *
	 * @return a list of all users, or an empty list if no users are found
	 * @throws RuntimeException if an exception occurs while fetching users
	 */
	@Override
	public List<User> getAllUsers() {
		try {
			logger.info("Started getAllUsers");
			List<User> userList = userRepository.findAll();

			if (userList == null || userList.isEmpty()) {
				logger.info("No users found");
				return Collections.emptyList();
			}

			logger.info("Total users fetched {}", userList.size());

			return userList;

		} catch (Exception ex) {
			logger.error("Exception while fetching users : {}", ex.getMessage(), ex);
			throw ex;
		}
	}

	/**
	 * Updates an existing user's details in MongoDB and returns the updated User
	 * object. Uses MongoTemplate findAndModify operation to retrieve the updated document.
	 *
	 * @param user the User object containing the ID and updated user details
	 * @return the updated User object with the latest details
	 * @throws RuntimeException if user validation fails, user ID is missing, or the user is not found
	 */
	@Override
	public User updateAndReturnUser(User user) {

		try {

			logger.info("Started updateAndReturnUser mobile number {}", user.getMobileNumber());

			validateUser(user);

			if (user.getId() == null || user.getId().trim().isEmpty()) {
				throw new RuntimeException("User Id is mandatory");
			}

			Query query = new Query(Criteria.where("id").is(user.getId()));

			Update update = new Update().set("fullName", user.getFullName()).set("mobileNumber", user.getMobileNumber())
					.set("email", user.getEmail());

			FindAndModifyOptions options = new FindAndModifyOptions().returnNew(true);
			User updatedUser = mongoTemplate.findAndModify(query, update, options, User.class);

			if (updatedUser == null) {
				throw new RuntimeException("User not found with Id : " + user.getId());
			}

			logger.info("User updated successfully with id {}", updatedUser.getId());

			return updatedUser;

		} catch (Exception ex) {

			logger.error("Exception while updating user mobile number {} : {}", user.getMobileNumber(), ex.getMessage(),
					ex);

			throw ex;
		}
	}

	/**
	 * Updates an existing user's details in MongoDB without returning the updated
	 * User object. Uses MongoTemplate updateFirst operation to update the matching document.
	 *
	 * @param user the User object containing the ID and updated user details
	 * @return a success message after updating the user
	 * @throws RuntimeException if user validation fails, user ID is missing, or the user is not found
	 */
	@Override
	public String updateUser(User user) {

		try {

			logger.info("Started updateUser mobile number {}", user.getMobileNumber());

			validateUser(user);

			if (user.getId() == null || user.getId().trim().isEmpty()) {
				throw new RuntimeException("User Id is mandatory");
			}

			Query query = new Query(Criteria.where("id").is(user.getId()));

			Update update = new Update().set("fullName", user.getFullName()).set("mobileNumber", user.getMobileNumber())
					.set("email", user.getEmail());

			UpdateResult result = mongoTemplate.updateFirst(query, update, User.class);

			if (result.getMatchedCount() == 0) {
				throw new RuntimeException("User not found with Id : " + user.getId());
			}

			logger.info("User updated successfully with id {}", user.getId());

			return "User Updated Successfully";

		} catch (Exception ex) {

			logger.error("Exception while updating user mobile number {} : {}", user.getMobileNumber(), ex.getMessage(),
					ex);

			throw ex;
		}
	}

	/**
	 * Deletes an existing user from MongoDB and returns the list of remaining users.
	 *
	 * Uses MongoTemplate findAndRemove operation to delete the user document.
	 * After successful deletion, retrieves all remaining users from the collection.
	 *
	 * @param id the unique ID of the user to be deleted
	 * @return the list of remaining users after deletion
	 * @throws RuntimeException if the user ID is null, empty, or the user is not found
	 */
	@Override
	public List<User> deleteAndReturnUser(String id) {
	    try {
	        logger.info("Started deleteAndReturnUser, id {}", id);

	        if (id == null || id.trim().isEmpty()) {
	            throw new RuntimeException("User Id is mandatory");
	        }

	        Query query = new Query(Criteria.where("id").is(id));

	        User deletedUser = mongoTemplate.findAndRemove(query, User.class);

	        if (deletedUser == null) {
	            throw new RuntimeException("User not found with Id : " + id);
	        }

	        logger.info("User deleted successfully with id {}", deletedUser.getId());

	        List<User> remainingUsers = mongoTemplate.findAll(User.class);

	        logger.info("Remaining users count {}", remainingUsers.size());

	        return remainingUsers;

	    } catch (Exception ex) {
	        logger.error("Exception while deleting user with id {} : {}", id, ex.getMessage(), ex);
	        throw ex;
	    }
	}
	/**
	 * Deletes an existing user from MongoDB without returning the deleted User
	 * object. Uses MongoTemplate remove operation to delete the matching document.
	 *
	 * @param id the unique ID of the user to be deleted
	 * @return a success message after deleting the user
	 * @throws RuntimeException if the user ID is null, empty, or the user is not found
	 */
	@Override
	public String deleteUser(String id) {

		try {

			logger.info("Started deleteUser, id {}", id);

			if (id == null || id.trim().isEmpty()) {
				throw new RuntimeException("User Id is mandatory");
			}

			Query query = new Query(Criteria.where("id").is(id));

			DeleteResult result = mongoTemplate.remove(query, User.class);

			if (result.getDeletedCount() == 0) {
				throw new RuntimeException("User not found with Id : " + id);
			}

			logger.info("User deleted successfully with id {}", id);

			return "User Deleted Successfully";

		} catch (Exception ex) {

			logger.error("Exception while deleting user with id {} : {}", id, ex.getMessage(), ex);

			throw ex;
		}
	}

}