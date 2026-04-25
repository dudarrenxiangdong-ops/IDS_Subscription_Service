package org.example.model;

public class RefDataRecord {
    
    private RefDataInfo before;
    private RefDataInfo after;
    
    public RefDataInfo getBefore() {
        return before;
    }
    
    public void setBefore(RefDataInfo before) {
        this.before = before;
    }
    
    public RefDataInfo getAfter() {
        return after;
    }
    
    public void setAfter(RefDataInfo after) {
        this.after = after;
    }
}
