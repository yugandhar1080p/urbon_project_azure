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
import com.ttw.urbon.constants.WorkConstants;
import com.ttw.urbon.entity.Work;
import com.ttw.urbon.repository.WorkRepository;
import com.ttw.urbon.service.WorkService;

@Service
public class WorkServiceImpl implements WorkService {
	
	private static final Logger logger = LoggerFactory.getLogger(WorkServiceImpl.class);
	
	@Autowired
	private WorkRepository workRepository;
	@Autowired
	private MongoTemplate mongoTemplate;
	
	/** Creates new work */
	@Override
	public Work createWork(Work work) {
		try {
			logger.info("Creating work... with name {} ",work.getName());

			Work savedWork = Optional.ofNullable(workRepository.save(work))
			        .orElseThrow(() -> new RuntimeException(WorkConstants.FAILED_TO_SAVE_WORK));

			logger.info("Work saved successfully with id {}", savedWork.getId());

			return savedWork;

		} catch (Exception ex) {
			logger.error("Exception while saving work : {}", ex.getMessage(), ex);
			throw ex;
		}
	}

	/** Retrieves work details from the MongoDB database using the specified user ID.	 */
	@Override
	public Work getWorkById(String id) {
		try {
			logger.info("Started getWorkById, id {}", id);

			if (id == null || id.trim().isEmpty()) {
				throw new RuntimeException(WorkConstants.ID_MANDATORY);
			}

			Work work = workRepository.findById(id)
					.orElseThrow(() ->
							new RuntimeException(
									WorkConstants.WORK_NOT_FOUND + id));

			logger.info("Work found with id {}", work.getId());

			return work;

		} catch (Exception ex) {
			logger.error("Exception while fetching work id {} : {}",
					id, ex.getMessage(), ex);
			throw ex;
		}
	}

	/** Retrieves all work details from the MongoDB database.	 */
	@Override
	public List<Work> getAllWorks() {
		try {
			logger.info("Started getAllWorks");

			List<Work> workList = workRepository.findAll();

			if (workList == null || workList.isEmpty()) {
				logger.info("No works found");
				return Collections.emptyList();
			}

			logger.info("Total works fetched {}", workList.size());

			return workList;

		} catch (Exception ex) {
			logger.error("Exception while fetching works : {}", ex.getMessage(), ex);
			throw ex;
		}
	}

	/**
	 * Updates an existing work details in MongoDB and returns the updated Work object.
	 * Uses MongoTemplate findAndModify operation to retrieve the updated document. 	 
	 */
	@Override
	public Work updateAndReturnWork(Work work) {
		try {
			logger.info("Started updateAndReturnWork");

			if (work.getId() == null || work.getId().trim().isEmpty()) {
				throw new RuntimeException(WorkConstants.ID_MANDATORY);
			}

			Query query = new Query(Criteria.where(WorkConstants.ID).is(work.getId()));

			Update update = new Update()
					.set(WorkConstants.NAME, work.getName());

			FindAndModifyOptions options = new FindAndModifyOptions().returnNew(true);

			Work updatedWork = mongoTemplate.findAndModify(query, update, options, Work.class);

			if (updatedWork == null) {
				throw new RuntimeException(WorkConstants.WORK_NOT_FOUND + work.getId());
			}

			logger.info("Work updated successfully with id {}", updatedWork.getId());

			return updatedWork;

		} catch (Exception ex) {
			logger.error("Exception while updating work : {}", ex.getMessage(), ex);
			throw ex;
		}
	}

	/**
	 * Updates an existing work details in MongoDB without returning the updated Work object. 
	 * Uses MongoTemplate updateFirst operation to update the matching document.
	 */
	@Override
	public String updateWork(Work work) {
		try {
			logger.info("Started updateWork");

			if (work.getId() == null || work.getId().trim().isEmpty()) {
				throw new RuntimeException(WorkConstants.ID_MANDATORY);
			}

			Query query = new Query(Criteria.where(WorkConstants.ID).is(work.getId()));

			Update update = new Update()
					.set(WorkConstants.NAME, work.getName());

			UpdateResult result = mongoTemplate.updateFirst(query, update, Work.class);

			if (result.getMatchedCount() == 0) {
				throw new RuntimeException(WorkConstants.WORK_NOT_FOUND + work.getId());
			}

			logger.info("Work updated successfully with id {}", work.getId());

			return WorkConstants.UPDATED_SUCCESSFULLY;

		} catch (Exception ex) {
			logger.error("Exception while updating work : {}", ex.getMessage(), ex);
			throw ex;
		}
	}

	/** Deletes an existing work details from MongoDB and returns the list of remaining work details. 	 */
	@Override
	public List<Work> deleteAndReturnRemainingWorks(String id) {
		try {
			logger.info("Started deleteWorkAndGetRemainingWorks, id {}", id);
			if (id == null || id.trim().isEmpty()) {
				throw new RuntimeException(WorkConstants.ID_MANDATORY);
			}

	        long deletedCount = workRepository.deleteWorkById(id);

	        if (deletedCount == 0) {
	            logger.warn("Work not found with id {}", id);
	        } else {
	            logger.info("Work deleted successfully, id {}", id);
	        }

			List<Work> remainingWorks = workRepository.findAll();

			logger.info("Remaining works count {}", remainingWorks.size());

			return remainingWorks;

		} catch (Exception ex) {
			logger.error("Exception while deleting work id {} : {}", id, ex.getMessage(), ex);
			throw ex;
		}
	}

	/** Deletes an existing work details from MongoDB without returning the deleted work details.		 */
	@Override
	public String deleteWork(String id) {
		try {
			logger.info("Started deleteWork, id {}", id);
			if (id == null || id.trim().isEmpty()) {
				throw new RuntimeException(WorkConstants.ID_MANDATORY);
			}
			
			long deletedCount = workRepository.deleteWorkById(id);

	        if (deletedCount == 0) {
	            throw new RuntimeException(WorkConstants.WORK_NOT_FOUND + id);
	        }

			logger.info("Work deleted successfully, id {}", id);

			return WorkConstants.DELETED_SUCCESSFULLY;

		} catch (Exception ex) {
			logger.error("Exception while deleting work id {} : {}", id, ex.getMessage(), ex);
			throw ex;
		}
	}

}
