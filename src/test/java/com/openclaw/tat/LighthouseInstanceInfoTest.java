package com.openclaw.tat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for LighthouseInstanceInfo
 */
class LighthouseInstanceInfoTest {

    @Test
    void testInstanceInfoCreation() {
        LighthouseInstanceInfo info = new LighthouseInstanceInfo(
            "lighthouse-12345",
            "my-instance",
            "RUNNING",
            "ap-guangzhou",
            "ap-guangzhou-1",
            "1.2.3.4",
            "2024-01-01T00:00:00Z",
            "2025-01-01T00:00:00Z"
        );
        
        assertEquals("lighthouse-12345", info.getInstanceId());
        assertEquals("my-instance", info.getInstanceName());
        assertEquals("RUNNING", info.getState());
        assertEquals("ap-guangzhou", info.getRegion());
        assertEquals("ap-guangzhou-1", info.getZone());
        assertEquals("1.2.3.4", info.getPublicIp());
        assertEquals("2024-01-01T00:00:00Z", info.getCreatedTime());
        assertEquals("2025-01-01T00:00:00Z", info.getExpiredTime());
    }
    
    @Test
    void testIsRunning() {
        LighthouseInstanceInfo running = new LighthouseInstanceInfo(
            "lighthouse-1", "test", "RUNNING", "ap-guangzhou", "ap-guangzhou-1", 
            "1.1.1.1", null, null
        );
        assertTrue(running.isRunning());
        
        LighthouseInstanceInfo stopped = new LighthouseInstanceInfo(
            "lighthouse-2", "test", "STOPPED", "ap-guangzhou", "ap-guangzhou-1",
            "2.2.2.2", null, null
        );
        assertFalse(stopped.isRunning());
        
        LighthouseInstanceInfo pending = new LighthouseInstanceInfo(
            "lighthouse-3", "test", "PENDING", "ap-guangzhou", "ap-guangzhou-1",
            "3.3.3.3", null, null
        );
        assertFalse(pending.isRunning());
    }
    
    @Test
    void testToString() {
        LighthouseInstanceInfo info = new LighthouseInstanceInfo(
            "lighthouse-123", "test-instance", "RUNNING", 
            "ap-guangzhou", "ap-guangzhou-1", "5.5.5.5", null, null
        );
        
        String str = info.toString();
        assertTrue(str.contains("lighthouse-123"));
        assertTrue(str.contains("test-instance"));
        assertTrue(str.contains("RUNNING"));
    }
    
    @Test
    void testNullPublicIp() {
        LighthouseInstanceInfo info = new LighthouseInstanceInfo(
            "lighthouse-456", "no-ip-instance", "RUNNING",
            "ap-guangzhou", "ap-guangzhou-1", null, null, null
        );
        
        assertNull(info.getPublicIp());
        assertFalse(info.isRunning()); // Still false because state is RUNNING but let's check the logic
    }
}
