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
import com.mongodb.client.result.UpdateResult;
import com.ttw.urbon.entity.User;
import com.ttw.urbon.repository.UserRepository;
import com.ttw.urbon.service.UserService;
import com.ttw.urbon.constants.UserConstants;

@Service
public class UserServiceImpl implements UserService {

	private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

	@Autowired
	private UserRepository userRepository;
	@Autowired
	private MongoTemplate mongoTemplate;

	/** Validates the User object before performing user-related operations. */
	private void validateUser(User user) {

		if (user == null) {
			throw new RuntimeException(UserConstants.USER_OBJECT_NULL);
		}

		if (user.getFullName() == null || user.getFullName().trim().isEmpty()) {
			throw new RuntimeException(UserConstants.FULL_NAME_MANDATORY);
		}

		if (user.getMobileNumber() == null || user.getMobileNumber().trim().isEmpty()) {
			throw new RuntimeException(UserConstants.MOBILE_NUMBER_MANDATORY);
		}
	}

	/** Creates a new user. */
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
			}).orElseThrow(() -> new RuntimeException(UserConstants.FAILED_TO_SAVE_USER));
		} catch (Exception ex) {
			logger.error("Exception while saving user mobile number {} : {}", user.getMobileNumber(), ex.getMessage(), ex);
			throw ex;
		}
	}

	/** Retrieves a user from the MongoDB database using the specified user ID. */
	@Override
	public User getUserById(String id) {
		try {
			logger.info("Started getUserById, id {}", id);
			if (id == null || id.trim().isEmpty()) {
				throw new RuntimeException(UserConstants.ID_MANDATORY);
			}
			return userRepository.findById(id).map(user -> {
				logger.info("User found with id {}", user.getId());
				return user;
			}).orElseThrow(() -> new RuntimeException(UserConstants.USER_NOT_FOUND + id));
		} catch (Exception ex) {
			logger.error("Exception while fetching user id {} : {}", id, ex.getMessage(), ex);
			throw ex;
		}
	}

	/** Retrieves all users from the MongoDB database.*/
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
	 * Updates an existing user's details in MongoDB and returns the updated User object.
	 * Uses MongoTemplate findAndModify operation to retrieve the updated document. 
	 */
	@Override
	public User updateAndReturnUser(User user) {
		try {
			logger.info("Started updateAndReturnUser mobile number {}", user.getMobileNumber());
			validateUser(user);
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
			logger.info("User updated successfully with id {}", updatedUser.getId());
			return updatedUser;
		} catch (Exception ex) {
			logger.error("Exception while updating user mobile number {} : {}", user.getMobileNumber(), ex.getMessage(), ex);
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
			logger.info("Started updateUser mobile number {}", user.getMobileNumber());
			validateUser(user);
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
			logger.info("User updated successfully with id {}", user.getId());
			return UserConstants.UPDATED_SUCCESSFULLY;
		} catch (Exception ex) {
			logger.error("Exception while updating user mobile number {} : {}", user.getMobileNumber(), ex.getMessage(), ex);
			throw ex;
		}
	}

	/** Deletes an existing user from MongoDB and returns the list of remaining users. */
	@Override
	public List<User> deleteUserAndGetRemainingUsers(String id) {
		try {
			logger.info("Started deleteUserAndGetRemainingUsers, id {}", id);
			if (id == null || id.trim().isEmpty()) {
				throw new RuntimeException(UserConstants.ID_MANDATORY);
			}
			userRepository.deleteById(id);
			logger.info("User deleted successfully id {}", id);
			List<User> remainingUsers = userRepository.findAll();
			logger.info("Remaining users count {}", remainingUsers.size());
			return remainingUsers;
		} catch (Exception ex) {
			logger.error("Exception while deleting user with id {} : {}", id, ex.getMessage(), ex);
			throw ex;
		}
	}

	/** Deletes an existing user from MongoDB without returning the deleted user details.	 */
	@Override
	public String deleteUser(String id) {
		try {
			logger.info("Started deleteUser, id {}", id);
			if (id == null || id.trim().isEmpty()) {
				throw new RuntimeException(UserConstants.ID_MANDATORY);
			}
			userRepository.deleteById(id);
			logger.info("User deleted successfully id {}", id);
			return UserConstants.DELETED_SUCCESSFULLY;
		} catch (Exception ex) {
			logger.error("Exception while deleting user with id {} : {}", id, ex.getMessage(), ex);
			throw ex;
		}
	}
}