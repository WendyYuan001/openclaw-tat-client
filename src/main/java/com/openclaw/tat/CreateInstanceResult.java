package com.openclaw.tat;

/**
 * Instance creation result
 */
public class CreateInstanceResult {
    private final boolean success;
    private final String instanceId;
    private final String error;
    
    public CreateInstanceResult(boolean success, String instanceId, String error) {
        this.success = success;
        this.instanceId = instanceId;
        this.error = error;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public String getInstanceId() {
        return instanceId;
    }
    
    public String getError() {
        return error;
    }
    
    @Override
    public String toString() {
        if (success) {
            return "CreateInstanceResult{success=true, instanceId=" + instanceId + "}";
        }
        return "CreateInstanceResult{success=false, error=" + error + "}";
    }
}
