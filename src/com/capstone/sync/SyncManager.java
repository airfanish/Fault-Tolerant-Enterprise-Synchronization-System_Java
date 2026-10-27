package com.capstone.sync;

import com.capstone.model.WorkItem;
import com.capstone.service.WorkItemService;
import java.util.Queue;
import java.util.LinkedList;

public class SyncManager {

	private WorkItemService outlookService;
	private WorkItemService dynamicsService;
	private Queue<PendingUpdate> pendingUpdates = new LinkedList<>();

	// constructor
	public SyncManager(WorkItemService outlookService, WorkItemService dynamicsService) {
		this.outlookService = outlookService;
		this.dynamicsService = dynamicsService;		
	}

	// allows the user interface to display the number of pending updates
	public int getPendingUpdateCount() {
		return pendingUpdates.size();
	}

	// syncs update
	public void synchronizeUpdate(WorkItem updatedItem, WorkItemService sourceService) {
		// validate workItem
		if (updatedItem == null) {
			throw new IllegalArgumentException("Work item cannot be null.");
		}

		WorkItemService targetService;

		// identify target service
		if (sourceService == outlookService) {
			targetService = dynamicsService;
		} else if (sourceService == dynamicsService) {
			targetService = outlookService;
		} else {
			throw new IllegalArgumentException("Invalid source service");
		}
		if (!sourceService.isAvailable()) {
			throw new IllegalStateException("Source service is unavailable.");
		}
		if (!targetService.isAvailable()) {
			// Queue update when target is unavailable
			PendingUpdate pendingUpdate = new PendingUpdate(updatedItem.getWorkItemId(), updatedItem, targetService);
			pendingUpdates.add(pendingUpdate);
			return;
		}

		WorkItem existingItem = targetService.getWorkItem(updatedItem.getWorkItemId());

		if (existingItem == null) {
			targetService.addWorkItem(updatedItem);
		} else {
			targetService.updateWorkItem(updatedItem);
		}
	}

	// eventually processes queued updates when an unavailable service comes online
	public void processPendingUpdates() {
		// implementation
		while (!pendingUpdates.isEmpty()) {
			PendingUpdate pendingUpdate = pendingUpdates.peek();

			WorkItemService targetService = pendingUpdate.getTargetService();
			// Check target availability
			if (!targetService.isAvailable()) {
				break;
			}
			// retrieve the queued work item
			WorkItem updatedItem = pendingUpdate.getUpdatedWorkItem();
			// check whether work item exists
			WorkItem existingItem = targetService.getWorkItem(updatedItem.getWorkItemId());
			// add or update work item
			if (existingItem == null) {
				targetService.addWorkItem(updatedItem);
			} else {
				targetService.updateWorkItem(updatedItem);
			}
			// remove the processed update
			pendingUpdates.poll();
		}
	}

	// controls simulated outages and recoveries
	public void setServiceAvailability(WorkItemService service, boolean available) {
		// validate service
		if (service != outlookService && service != dynamicsService) {
			throw new IllegalArgumentException("Invalid service.");
		}
		if (!available) {
			WorkItemService otherService;

			// identify which service is not being changed
			if (service == outlookService) {
				otherService = dynamicsService;
			} else {
				otherService = outlookService;
			}
			if (!otherService.isAvailable()) {
				throw new IllegalStateException("Both services cannot be offline simultaneously.");
			}
		}
		// change service availability
		service.setAvailable(available);
		// process updates after recover
		if (available) {
			processPendingUpdates();
		}

	}
}
