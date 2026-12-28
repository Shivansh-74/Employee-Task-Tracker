package com.tracker.enums;
public enum TaskStatus {
    ASSIGNED("Assigned"), IN_PROGRESS("In Progress"), TASK_DONE("Task Done"),
    TESTING_DONE("Testing Done"), COMMIT_DONE("Commit Done"), ON_HOLD("On Hold");
    private final String label;
    TaskStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
