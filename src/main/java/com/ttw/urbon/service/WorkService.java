package com.ttw.urbon.service;

import java.util.List;
import com.ttw.urbon.entity.Work;

public interface WorkService {
	
	Work createWork(Work work);
	
	Work getWorkById(String id);
	
	List<Work> getAllWorks();
	
	Work updateAndReturnWork(Work work);
	
	String updateWork(Work work);
	
	List<Work> deleteAndReturnRemainingWorks(String id);
	
	String deleteWork(String id);
	
	List<Work> getAllWorks(String timeZone);
}

