package com.capstone.service;

import java.util.List;
import java.util.ArrayList;

import com.capstone.model.WorkItem;

public class DynamicsService implements WorkItemService {

	private ArrayList<WorkItem> workItems = new ArrayList<>();
	private boolean available = true;

	@Override
	public void addWorkItem(WorkItem item) {
		// Check service availability
		if (!isAvailable()) {
			// Handle unavailable service
			throw new IllegalStateException("Dynamics service is unavailable");
		}

		// Validate the work item
		if (item == null) {
			throw new IllegalArgumentException("Work item cannot be null");
		}

		// validate work item id
		if (item.getWorkItemId() == null) {
			throw new IllegalArgumentException("Work item ID cannot be null");
		}

		// validate blank entries
		if (item.getWorkItemId().isBlank()) {
			throw new IllegalArgumentException("Work item ID cannot be blank.");
		}

		// ID validation
		if (getWorkItem(item.getWorkItemId()) != null) {
			throw new IllegalArgumentException("Work item ID already exists.");
		}

		// Add a copy to workItems
		workItems.add(new WorkItem(item));

	}

	@Override
	public WorkItem getWorkItem(String workItemId) {
		// Check service availability
		if (!isAvailable()) {
			// Handle unavailable service
			throw new IllegalStateException("Dynamics service is unavailable");
		}

		// Validate the work item id
		if (workItemId == null) {
			throw new IllegalArgumentException("Work item ID cannot be null");
		}

		// validate blank entries
		if (workItemId.isBlank()) {
			throw new IllegalArgumentException("Work item ID cannot be blank.");
		}

		for (WorkItem item : workItems) {
			if (item.getWorkItemId().equals(workItemId)) {
				return new WorkItem(item);
			}
		}
		return null;
	}

	@Override
	public List<WorkItem> getAllWorkItems() {
		// Check service availability
		if (!isAvailable()) {
			// Handle unavailable service
			throw new IllegalStateException("Dynamics service is unavailable");
		}

		// list containing copies of work items
		List<WorkItem> copies = new ArrayList<>();

		for (WorkItem item : workItems) {
			copies.add(new WorkItem(item));
		}
		return copies;
	}

	@Override
	public void updateWorkItem(WorkItem item) {
		// Availability check
		if (!isAvailable()) {
			// Handle unavailable service
			throw new IllegalStateException("Dynamics service is unavailable");
		}

		// reject null input
		if (item == null) {
			throw new IllegalArgumentException("Work item cannot be null");
		}

		// validate work item id
		if (item.getWorkItemId() == null) {
			throw new IllegalArgumentException("Work item ID cannot be null");
		}

		// validate blank entries
		if (item.getWorkItemId().isBlank()) {
			throw new IllegalArgumentException("Work item ID cannot be blank.");
		}

		for (WorkItem existingItem : workItems) {
			if (existingItem.getWorkItemId().equals(item.getWorkItemId())) {
				existingItem.setAssignedTo(item.getAssignedTo());
				existingItem.setStatus(item.getStatus());
				return;
			}
		}

		// handle a nonexistent work item
		throw new IllegalArgumentException("Work item not found");

	}

	@Override
	public boolean isAvailable() {
		// Return the current service availability
		return available;
	}

	@Override
	public void setAvailable(boolean available) {
		this.available = available;

	}

}
