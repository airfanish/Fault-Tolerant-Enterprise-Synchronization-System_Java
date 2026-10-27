package com.capstone.test;

import com.capstone.model.WorkItem;
import com.capstone.service.OutlookService;
import com.capstone.service.DynamicsService;
import com.capstone.sync.SyncManager;
import com.capstone.model.WorkItemStatus;

public class SyncManagerTest {

	public static void main(String[] args) {
		// initialize outlookService
		OutlookService outlookService = new OutlookService();
		// initialize dynamicsService
		DynamicsService dynamicsService = new DynamicsService();
		// object initialization
		SyncManager syncManager = new SyncManager(outlookService, dynamicsService);

		// first test workItem
		WorkItem testItem = new WorkItem("W001", "T001", "Order status inquiry.");
		// add item to outlook
		outlookService.addWorkItem(testItem);
		// sync work item
		syncManager.synchronizeUpdate(testItem, outlookService);
		// verify the sync
		WorkItem syncedItem = dynamicsService.getWorkItem("W001");

		// check test result
		if (syncedItem != null) {
			System.out.println("PASS: Work item synchronized to Dynamics");
		} else {
			System.out.println("FAIL: Work item was not syncronized to Dynamics");
		}

		// outage testing - outlook
		syncManager.setServiceAvailability(outlookService, false);
		// verify outlook is offline
		if (!outlookService.isAvailable()) {
			System.out.println("PASS: Outlook is offline.");
		}
		// status update
		syncedItem.setStatus(WorkItemStatus.IN_PROGRESS);
		// save the updated status in dynamics
		dynamicsService.updateWorkItem(syncedItem);
		// sync while outlook is offline
		syncManager.synchronizeUpdate(syncedItem, dynamicsService);

		// verify pending update queue
		if (syncManager.getPendingUpdateCount() == 1) {
			System.out.println("PASS: Update queued while Outlook is offline.");
		}
		// restore outlook
		syncManager.setServiceAvailability(outlookService, true);

		// verify queue is empty
		if (syncManager.getPendingUpdateCount() == 0) {
			System.out.println("PASS: Pending queue cleared after recovery.");
		}

		// verify updated status in outlook
		WorkItem recoveredItem = outlookService.getWorkItem("W001");
		// verify recovered work item status
		if (recoveredItem != null && recoveredItem.getStatus() == WorkItemStatus.IN_PROGRESS) {
			System.out.println("PASS: Outlook received the queued status update.");
		}

		// test simultaneous outage safeguard
		syncManager.setServiceAvailability(outlookService, false);
		try {
			syncManager.setServiceAvailability(dynamicsService, false);
			System.out.println("FAIL: Both service were allowed offline.");
		} catch (IllegalStateException e) {
			System.out.println("PASS: Simultaneous outage prevented.");
		}
	}
}
