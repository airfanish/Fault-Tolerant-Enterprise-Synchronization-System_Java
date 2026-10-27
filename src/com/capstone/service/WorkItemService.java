package com.capstone.service;

import com.capstone.model.WorkItem;
import java.util.List;

public interface WorkItemService {

	void addWorkItem(WorkItem item);
	
	WorkItem getWorkItem(String workItemId);
	
	List<WorkItem> getAllWorkItems();
	
	//allows Outlook and Dynamics to update an existing work item
	void updateWorkItem(WorkItem item);
	
	//checks whether the simulated Outlook or Dynamics service is currently online
	boolean isAvailable();
	
	//allows the app to simulate taking Outlook or Dynamics offline/online
	void setAvailable(boolean available);
}
