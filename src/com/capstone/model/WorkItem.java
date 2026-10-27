package com.capstone.model;

public class WorkItem {

	private String workItemId;
	private String threadId;
	private String subject;
	private String assignedTo;
	private WorkItemStatus status;
	
	public WorkItem(String workItemId, String threadId, String subject) {
		this.workItemId = workItemId;
		this.threadId = threadId;
		this.subject = subject;
		this.assignedTo = "Unassigned";
		this.status = WorkItemStatus.NEW;
	}
	
	public WorkItem(WorkItem other) {
		this.workItemId = other.workItemId;
		this.threadId = other.threadId;
		this.subject = other.subject;
		this.assignedTo = other.assignedTo;
		this.status = other.status;
	}

	public String getWorkItemId() {
		return workItemId;
	}

	public String getThreadId() {
		return threadId;
	}

	public String getSubject() {
		return subject;
	}

	public String getAssignedTo() {
		return assignedTo;
	}

	public WorkItemStatus getStatus() {
		return status;
	}

	public void setAssignedTo(String assignedTo) {
		this.assignedTo = assignedTo;
	}

	public void setStatus(WorkItemStatus status) {
		this.status = status;
	}
	
	
}

