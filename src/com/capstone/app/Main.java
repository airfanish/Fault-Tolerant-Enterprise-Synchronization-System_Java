
package com.capstone.app;

import java.util.List;
import java.util.Scanner;

import com.capstone.model.WorkItem;
import com.capstone.model.WorkItemStatus;
import com.capstone.service.WorkItemService;
import com.capstone.service.OutlookService;
import com.capstone.service.DynamicsService;
import com.capstone.sync.SyncManager;

public class Main {

    public static void main(String[] args) {

        OutlookService outlookService = new OutlookService();
        DynamicsService dynamicsService = new DynamicsService();

        SyncManager syncManager =
                new SyncManager(outlookService, dynamicsService);

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("Email Case Synchronization System");
        System.out.println("Outlook and Dynamics 365 Simulation");

        while (running) {

            System.out.println("\n---------- MAIN MENU ----------");
            System.out.println("1. Create Outlook Work Item");
            System.out.println("2. Synchronize Work Item");
            System.out.println("3. View Work Items");
            System.out.println("4. Update Work Item");
            System.out.println("5. Simulate Service Outage or Recovery");
            System.out.println("6. View Pending Updates");
            System.out.println("7. Exit");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine();

            switch (choice) {

                case "1":
                    try {
                        System.out.print("Enter Work Item ID: ");
                        String workItemId = scanner.nextLine();

                        System.out.print("Enter Thread ID: ");
                        String threadId = scanner.nextLine();

                        System.out.print("Enter Subject: ");
                        String subject = scanner.nextLine();

                        WorkItem item =
                                new WorkItem(workItemId, threadId, subject);

                        outlookService.addWorkItem(item);

                        System.out.println(
                                "Work item successfully created in Outlook.");

                    } catch (IllegalArgumentException | IllegalStateException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;

                case "2":
                    try {
                        System.out.print("Enter Work Item ID to synchronize: ");
                        String syncId = scanner.nextLine();

                        WorkItem itemToSync =
                                outlookService.getWorkItem(syncId);

                        if (itemToSync == null) {
                            System.out.println(
                                    "Work item not found in Outlook.");
                        } else {

                            syncManager.synchronizeUpdate(
                                    itemToSync, outlookService);

                            if (dynamicsService.isAvailable()) {
                                System.out.println(
                                        "Work item synchronized to Dynamics 365.");
                            } else {
                                System.out.println(
                                        "Dynamics 365 is offline. Update queued.");
                            }
                        }

                    } catch (IllegalArgumentException | IllegalStateException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;

                case "3":
                    System.out.println(
                            "\n----- OUTLOOK WORK ITEMS -----");

                    if (outlookService.isAvailable()) {
                        displayWorkItems(
                                outlookService.getAllWorkItems());
                    } else {
                        System.out.println(
                                "Outlook service is offline.");
                    }

                    System.out.println(
                            "\n----- DYNAMICS 365 WORK ITEMS -----");

                    if (dynamicsService.isAvailable()) {
                        displayWorkItems(
                                dynamicsService.getAllWorkItems());
                    } else {
                        System.out.println(
                                "Dynamics 365 service is offline.");
                    }
                    break;

                case "4":
                    try {
                        System.out.print(
                                "Update which service (1=Outlook, 2=Dynamics): ");

                        String serviceChoice = scanner.nextLine();
                        WorkItemService selectedService;

                        if (serviceChoice.equals("1")) {
                            selectedService = outlookService;
                        } else if (serviceChoice.equals("2")) {
                            selectedService = dynamicsService;
                        } else {
                            System.out.println(
                                    "Invalid service selection.");
                            break;
                        }

                        System.out.print("Enter Work Item ID: ");
                        String updateId = scanner.nextLine();

                        WorkItem itemToUpdate =
                                selectedService.getWorkItem(updateId);

                        if (itemToUpdate == null) {
                            System.out.println(
                                    "Work item not found.");
                            break;
                        }

                        System.out.print("Enter new assignment: ");
                        String newAssignment = scanner.nextLine();

                        System.out.println("Select new status:");
                        System.out.println("1. NEW");
                        System.out.println("2. IN_PROGRESS");
                        System.out.println("3. COMPLETED");
                        System.out.print("Selection: ");

                        String statusChoice = scanner.nextLine();
                        WorkItemStatus newStatus;

                        switch (statusChoice) {

                            case "1":
                                newStatus = WorkItemStatus.NEW;
                                break;

                            case "2":
                                newStatus = WorkItemStatus.IN_PROGRESS;
                                break;

                            case "3":
                                newStatus = WorkItemStatus.COMPLETED;
                                break;

                            default:
                                System.out.println(
                                        "Invalid status selection.");
                                continue;
                        }

                        itemToUpdate.setAssignedTo(newAssignment);
                        itemToUpdate.setStatus(newStatus);

                        selectedService.updateWorkItem(itemToUpdate);

                        System.out.println(
                                "Work item updated successfully.");

                        System.out.print(
                                "Synchronize update now? (Y/N): ");

                        String syncChoice = scanner.nextLine();

                        if (syncChoice.equalsIgnoreCase("Y")) {

                            int pendingBefore =
                                    syncManager.getPendingUpdateCount();

                            syncManager.synchronizeUpdate(
                                    itemToUpdate, selectedService);

                            if (syncManager.getPendingUpdateCount()
                                    > pendingBefore) {
                                System.out.println(
                                        "Update queued for synchronization.");
                            } else {
                                System.out.println(
                                        "Update synchronized successfully.");
                            }
                        }

                    } catch (IllegalArgumentException | IllegalStateException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;

                case "5":
                    try {
                        System.out.print(
                                "Select service (1=Outlook, 2=Dynamics): ");

                        String selected = scanner.nextLine();
                        WorkItemService service;

                        if (selected.equals("1")) {
                            service = outlookService;
                        } else if (selected.equals("2")) {
                            service = dynamicsService;
                        } else {
                            System.out.println(
                                    "Invalid service selection.");
                            break;
                        }

                        System.out.println("1. Take service offline");
                        System.out.println("2. Restore service online");
                        System.out.print("Selection: ");

                        String action = scanner.nextLine();

                        if (action.equals("1")) {

                            syncManager.setServiceAvailability(
                                    service, false);

                            System.out.println(
                                    "Service is now offline.");

                        } else if (action.equals("2")) {

                            syncManager.setServiceAvailability(
                                    service, true);

                            System.out.println(
                                    "Service restored online.");

                            System.out.println(
                                    "Pending updates remaining: "
                                    + syncManager.getPendingUpdateCount());

                        } else {
                            System.out.println(
                                    "Invalid selection.");
                        }

                    } catch (IllegalArgumentException | IllegalStateException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;

                case "6":
                    System.out.println(
                            "Pending synchronization updates: "
                            + syncManager.getPendingUpdateCount());
                    break;

                case "7":
                    running = false;
                    System.out.println("Exiting application.");
                    break;

                default:
                    System.out.println(
                            "Invalid selection. Please try again.");
            }
        }

        scanner.close();
    }

    private static void displayWorkItems(List<WorkItem> items) {

        if (items.isEmpty()) {
            System.out.println("No work items found.");
            return;
        }

        for (WorkItem item : items) {

            System.out.println(
                    "Work Item ID: " + item.getWorkItemId());

            System.out.println(
                    "Thread ID: " + item.getThreadId());

            System.out.println(
                    "Subject: " + item.getSubject());

            System.out.println(
                    "Assigned To: " + item.getAssignedTo());

            System.out.println(
                    "Status: " + item.getStatus());

            System.out.println("------------------------------");
        }
    }
}
