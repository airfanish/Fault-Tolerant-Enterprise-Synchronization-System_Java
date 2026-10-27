package com.capstone.sync;

import com.capstone.model.WorkItem;
import com.capstone.service.WorkItemService;

public class PendingUpdate {

	private String workItemId;
	private WorkItem updatedWorkItem;
	private WorkItemService targetService;

	// constructor
	public PendingUpdate(String workItemId, WorkItem updatedWorkItem, WorkItemService targetService) {
		this.workItemId = workItemId;
		this.updatedWorkItem = new WorkItem(updatedWorkItem);
		this.targetService = targetService;
	}

	public String getWorkItemId() {
		return workItemId;
	}

	public WorkItem getUpdatedWorkItem() {
		return updatedWorkItem;
	}

	public WorkItemService getTargetService() {
		return targetService;
	}
}
