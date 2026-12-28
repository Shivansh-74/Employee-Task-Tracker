package com.tracker.enums;
public enum Priority {
    CRITICAL("Critical", 1), HIGH("High", 2), MEDIUM("Medium", 3), LOW("Low", 4);
    private final String label; private final int rank;
    Priority(String label, int rank) { this.label = label; this.rank = rank; }
    public String getLabel() { return label; }
    public int getRank() { return rank; }
}
