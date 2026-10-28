
package com.capstone.test;

import java.util.List;

import com.capstone.model.WorkItem;
import com.capstone.model.WorkItemStatus;
import com.capstone.service.OutlookService;
import com.capstone.service.DynamicsService;
import com.capstone.sync.SyncManager;

public class SyncManagerTest {

	public static void main(String[] args) {

		// Initialize services
		OutlookService outlookService = new OutlookService();
		DynamicsService dynamicsService = new DynamicsService();
		SyncManager syncManager = new SyncManager(outlookService, dynamicsService);

		// First test work item
		WorkItem testItem = new WorkItem("W001", "T001", "Order status inquiry.");

		// Add item to Outlook
		outlookService.addWorkItem(testItem);

		// Measure single-item synchronization performance
		long startTime = System.nanoTime();

		syncManager.synchronizeUpdate(testItem, outlookService);

		long endTime = System.nanoTime();

		double elapsedMs = (endTime - startTime) / 1_000_000.0;

		System.out.println("Synchronization time: " + elapsedMs + " ms");

		// Verify synchronization
		WorkItem syncedItem = dynamicsService.getWorkItem("W001");

		if (syncedItem != null) {
			System.out.println("PASS: Work item synchronized to Dynamics");
		} else {
			System.out.println("FAIL: Work item was not synchronized to Dynamics");
		}

		// Duplicate-prevention test
		syncManager.synchronizeUpdate(testItem, outlookService);

		List<WorkItem> workItems = dynamicsService.getAllWorkItems();

		int duplicateCount = 0;

		for (WorkItem item : workItems) {
			if (item.getWorkItemId().equals("W001")) {
				duplicateCount++;
			}
		}

		if (duplicateCount == 1) {
			System.out.println("PASS: No duplicate work items created");
		} else {
			System.out.println("FAIL: Duplicate prevention test failed.");
		}

		// Assignment-consistency test
		syncedItem.setAssignedTo("Employee A");

		dynamicsService.updateWorkItem(syncedItem);

		syncManager.synchronizeUpdate(syncedItem, dynamicsService);

		WorkItem assignedItem = outlookService.getWorkItem("W001");

		if (assignedItem != null && assignedItem.getAssignedTo().equals("Employee A")) {
			System.out.println("PASS: Assignment synchronized to Outlook.");
		} else {
			System.out.println("FAIL: Assignment not synchronized to Outlook.");
		}

		// Invalid-input test
		try {
			syncManager.synchronizeUpdate(null, outlookService);

			System.out.println("FAIL: Invalid input was incorrectly accepted.");

		} catch (IllegalArgumentException e) {
			System.out.println("PASS: Invalid input was correctly rejected.");
		}

		// Blank work-item ID test
		WorkItem blankIdItem = new WorkItem("", "T002", "Invalid ID test");

		try {
			dynamicsService.addWorkItem(blankIdItem);

			System.out.println("FAIL: Blank work item ID was accepted.");

		} catch (IllegalArgumentException e) {
			System.out.println("PASS: Blank work item ID rejected.");
		}

		// Outage testing - Outlook
		syncManager.setServiceAvailability(outlookService, false);

		// Verify Outlook is offline
		if (!outlookService.isAvailable()) {
			System.out.println("PASS: Outlook is offline.");
		}

		// Verify offline source cannot synchronize
		try {
			syncManager.synchronizeUpdate(testItem, outlookService);

			System.out.println("FAIL: Synchronization allowed from offline source.");

		} catch (IllegalStateException e) {
			System.out.println("PASS: Synchronization rejected from offline source.");
		}

		// Update status in Dynamics
		syncedItem.setStatus(WorkItemStatus.IN_PROGRESS);

		dynamicsService.updateWorkItem(syncedItem);

		// Synchronize while Outlook is offline
		syncManager.synchronizeUpdate(syncedItem, dynamicsService);

		// Verify pending update queue
		if (syncManager.getPendingUpdateCount() == 1) {
			System.out.println("PASS: Update queued while Outlook is offline.");
		}

		// Retry pending updates while Outlook remains offline
		syncManager.processPendingUpdates();

		if (syncManager.getPendingUpdateCount() == 1) {
			System.out.println("PASS: Pending update retained while Outlook remains offline.");
		} else {
			System.out.println("FAIL: Pending update was lost during continued outage.");
		}

		// Restore Outlook
		syncManager.setServiceAvailability(outlookService, true);

		// Verify queue is empty
		if (syncManager.getPendingUpdateCount() == 0) {
			System.out.println("PASS: Pending queue cleared after recovery.");
		}

		// Verify updated status in Outlook
		WorkItem recoveredItem = outlookService.getWorkItem("W001");

		if (recoveredItem != null && recoveredItem.getStatus() == WorkItemStatus.IN_PROGRESS) {
			System.out.println("PASS: Outlook received the queued status update.");
		}

		// Test simultaneous outage safeguard
		syncManager.setServiceAvailability(outlookService, false);

		try {
			syncManager.setServiceAvailability(dynamicsService, false);

			System.out.println("FAIL: Both services were allowed offline.");

		} catch (IllegalStateException e) {
			System.out.println("PASS: Simultaneous outage prevented.");
		}

		// Performance workload test - 10 work items
		// Use separate services to isolate this test
		OutlookService performOutlookService = new OutlookService();

		DynamicsService performDynamicsService = new DynamicsService();

		SyncManager performSyncManager = new SyncManager(performOutlookService, performDynamicsService);

		// Measure total workload execution time
		long perfStartTime = System.nanoTime();

		for (int i = 1; i <= 10; i++) {

			WorkItem performItem = new WorkItem("PERF" + i, "THREAD" + i, "Performance test");

			performOutlookService.addWorkItem(performItem);

			performSyncManager.synchronizeUpdate(performItem, performOutlookService);
		}

		long perfEndTime = System.nanoTime();

		double perfElapsedMs = (perfEndTime - perfStartTime) / 1_000_000.0;

		System.out.println("10-item workload time: " + perfElapsedMs + " ms");

		// Verify all 10 work items reached Dynamics
		if (performDynamicsService.getAllWorkItems().size() == 10) {
			System.out.println("PASS: All 10 work items synchronized.");
		} else {
			System.out.println("FAIL: 10-item synchronization workload incomplete.");
		}

	}
}
