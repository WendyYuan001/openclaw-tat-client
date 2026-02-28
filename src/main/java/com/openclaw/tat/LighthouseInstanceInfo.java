package com.openclaw.tat;

/**
 * Lighthouse instance information
 */
public class LighthouseInstanceInfo {
    private final String instanceId;
    private final String instanceName;
    private final String state;
    private final String region;
    private final String zone;
    private final String publicIp;
    private final String createdTime;
    private final String expiredTime;
    
    public LighthouseInstanceInfo(String instanceId, String instanceName, String state, 
                                 String region, String zone, String publicIp,
                                 String createdTime, String expiredTime) {
        this.instanceId = instanceId;
        this.instanceName = instanceName;
        this.state = state;
        this.region = region;
        this.zone = zone;
        this.publicIp = publicIp;
        this.createdTime = createdTime;
        this.expiredTime = expiredTime;
    }
    
    public String getInstanceId() {
        return instanceId;
    }
    
    public String getInstanceName() {
        return instanceName;
    }
    
    public String getState() {
        return state;
    }
    
    public String getRegion() {
        return region;
    }
    
    public String getZone() {
        return zone;
    }
    
    public String getPublicIp() {
        return publicIp;
    }
    
    public String getCreatedTime() {
        return createdTime;
    }
    
    public String getExpiredTime() {
        return expiredTime;
    }
    
    public boolean isRunning() {
        return "RUNNING".equals(state);
    }
    
    @Override
    public String toString() {
        return "LighthouseInstanceInfo{" +
                "instanceId='" + instanceId + '\'' +
                ", instanceName='" + instanceName + '\'' +
                ", state='" + state + '\'' +
                ", publicIp='" + publicIp + '\'' +
                '}';
    }
}
