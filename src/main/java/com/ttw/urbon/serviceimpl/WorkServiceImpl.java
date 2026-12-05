package com.ttw.urbon.serviceimpl;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Comparator;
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
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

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
			
			 work.setInsertedOnTime(Instant.now());
		     work.setUpdatedOnTime(Instant.now());

			Work savedWork = Optional.ofNullable(workRepository.save(work))
			        .orElseThrow(() -> new RuntimeException(WorkConstants.FAILED_TO_SAVE_WORK));

			logger.info("Work saved successfully with id {}", savedWork.getId());

			return savedWork;

		} catch (Exception ex) {
			logger.error("Exception while saving work name {} : {}",work.getName(), ex.getMessage(), ex);
			throw ex;
		}
	}

	/** Retrieves work details from the MongoDB database using the specified user ID.	 */
	@Override
	public Work getWorkById(String id) {
		try {
			logger.info("Started getWorkById, id {}", id);

			if (!StringUtils.hasText(id)) {
				throw new RuntimeException(WorkConstants.ID_MANDATORY);
			}

			Work work = workRepository.findById(id)
					.orElseThrow(() ->
							new RuntimeException(
									WorkConstants.WORK_NOT_FOUND + id));

			logger.info("Work found with id {}", work.getId());

			return work;

		} catch (Exception ex) {
			logger.error("Exception while fetching work id {} : {}", id, ex.getMessage(), ex);
			throw ex;
		}
	}

	/** Retrieves all work details from the MongoDB database.	 */
	@Override
	public List<Work> getAllWorks() {
		try {
			logger.info("Started getAllWorks");

			List<Work> workList = workRepository.findAll();

			if (CollectionUtils.isEmpty(workList)) {
				logger.info("No works found");
				return Collections.emptyList();
			}
			 workList.forEach(work -> 
	            logger.info("Fetched work with id {}", work.getId()));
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
			logger.info("Started updateAndReturnWork id {}" ,work.getId());

			if (!StringUtils.hasText(work.getId())){
				throw new RuntimeException(WorkConstants.ID_MANDATORY);
			}

			Query query = new Query(Criteria.where(WorkConstants.ID).is(work.getId()));

			Update update = new Update()
					.set(WorkConstants.NAME, work.getName())
					.set(WorkConstants.UPDATED_ON, Instant.now());

			FindAndModifyOptions options = new FindAndModifyOptions().returnNew(true);

			Work updatedWork = mongoTemplate.findAndModify(query, update, options, Work.class);

			if (updatedWork == null) {
				throw new RuntimeException(WorkConstants.WORK_NOT_FOUND + work.getId());
			}

			logger.info("Work updated successfully with id {}", updatedWork.getId());

			return updatedWork;

		} catch (Exception ex) {
			logger.error("Exception while updating work id {} : {}",work.getId(), ex.getMessage(), ex);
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
			logger.info("Started updateWork id {} ", work.getId());

			if (!StringUtils.hasText(work.getId())) {
				throw new RuntimeException(WorkConstants.ID_MANDATORY);
			}

			Query query = new Query(Criteria.where(WorkConstants.ID).is(work.getId()));

			Update update = new Update()
					.set(WorkConstants.NAME, work.getName())
					.set(WorkConstants.UPDATED_ON, Instant.now());

			UpdateResult result = mongoTemplate.updateFirst(query, update, Work.class);

			if (result.getMatchedCount() == 0) {
				throw new RuntimeException(WorkConstants.WORK_NOT_FOUND + work.getId());
			}

			logger.info("Work updated successfully with id {}", work.getId());

			return WorkConstants.UPDATED_SUCCESSFULLY;

		} catch (Exception ex) {
			logger.error("Exception while updating work id {} : {}", work.getId(), ex.getMessage(), ex);
			throw ex;
		}
	}

	/** Deletes an existing work details from MongoDB and returns the list of remaining work details. 	 */
	@Override
	public List<Work> deleteAndReturnRemainingWorks(String id) {
		try {
			logger.info("Started deleteWorkAndGetRemainingWorks, id {}", id);
			if (!StringUtils.hasText(id)) {
				throw new RuntimeException(WorkConstants.ID_MANDATORY);
			}
			workRepository.deleteById(id);
			List<Work> remainingWorks = workRepository.findAll();

			logger.info("Work deleted, id {} , Remaining works count {}", id, remainingWorks.size());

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
			if (!StringUtils.hasText(id)) {
				throw new RuntimeException(WorkConstants.ID_MANDATORY);
			}
			workRepository.deleteById(id);
			logger.info("Work deleted successfully, id {}", id);

			return WorkConstants.DELETED_SUCCESSFULLY;

		} catch (Exception ex) {
			logger.error("Exception while deleting work id {} : {}", id, ex.getMessage(), ex);
			throw ex;
		}
	}
	
	/** Removes old Work records and retains latest configured records. */	
	private void cleanupOldWorks() {
	    try {
	        logger.info("Started cleanupOldWorks maxRecords {}", WorkConstants.MAX_WORK_RECORDS);
	        List<Work> workList = workRepository.findAll();
	        if (CollectionUtils.isEmpty(workList)) {
	            logger.info("No works found for cleanup");
	            return;
	        }
	        if (workList.size() <= WorkConstants.MAX_WORK_RECORDS) {
	            logger.info("No records eligible for deletion count {}",
	                    workList.size());
	            return;
	        }
	        workList.sort(
	                Comparator.comparing(
	                        Work::getInsertedOnTime,
	                        Comparator.nullsFirst(Comparator.naturalOrder())));
	        int recordsToDelete = workList.size() - WorkConstants.MAX_WORK_RECORDS;
	        workRepository.deleteAll(workList.subList(0, recordsToDelete));
	        logger.info("Old work records deleted count {}", recordsToDelete);
	    } catch (Exception ex) {
	        logger.error("Exception while cleaning work records count {} : {}", WorkConstants.MAX_WORK_RECORDS, ex.getMessage(), ex);
	        throw ex;
	    }
	}
	 /**
	 * this scheduler will run for every 1 min.
	 */
	@Scheduled(fixedRate = 1000*60)// 1 min
	    public void cleanupWorks() {
		 	logger.info("cleanupWorks Scheduler started....");
	        cleanupOldWorks();
	        logger.info("cleanupWorks Scheduler ended...");
	    }
	
	/**
	 * Fetches all works and converts timestamps to the requested timezone.
	 */
	@Override
	public List<Work> getAllWorks(String timeZone) {
	    try {
	        logger.info("Started fetching works for timezone {}", timeZone);
	        if (!StringUtils.hasText(timeZone)) {
	            throw new RuntimeException(WorkConstants.INVALID_TIME_ZONE);
	        }
	        ZoneId zoneId = ZoneId.of(timeZone);
	        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(WorkConstants.DATE_TIME_PATTERN);
	        List<Work> workList = workRepository.findAll();
	        if (CollectionUtils.isEmpty(workList)) {
	            logger.info("No works found for timezone {}", timeZone);
	            return Collections.emptyList();
	        }
	        logger.info("Fetched work count {}", workList.size());
	        workList.forEach(work -> { 
	        	work.setInsertedOnTimeZone(
	                    work.getInsertedOnTime() == null ? null : work.getInsertedOnTime()
	                                    .atZone(zoneId)
	                                    .format(formatter));

	            work.setUpdatedOnTimeZone(
	                    work.getUpdatedOnTime() == null ? null : work.getUpdatedOnTime()
	                                    .atZone(zoneId)
	                                    .format(formatter));
	        });
	        return workList;
	    }catch (Exception ex) {
	        logger.error("Exception while fetching works for timezone {} : {}", timeZone, ex.getMessage(), ex);
	        throw ex;
	    }
	}
}

