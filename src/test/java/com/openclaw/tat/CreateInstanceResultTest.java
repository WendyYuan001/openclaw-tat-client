package com.openclaw.tat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for CreateInstanceResult
 */
class CreateInstanceResultTest {

    @Test
    void testSuccessfulCreation() {
        CreateInstanceResult result = new CreateInstanceResult(true, "lighthouse-12345", null);
        
        assertTrue(result.isSuccess());
        assertEquals("lighthouse-12345", result.getInstanceId());
        assertNull(result.getError());
    }
    
    @Test
    void testFailedCreation() {
        CreateInstanceResult result = new CreateInstanceResult(false, null, "Instance quota exceeded");
        
        assertFalse(result.isSuccess());
        assertNull(result.getInstanceId());
        assertEquals("Instance quota exceeded", result.getError());
    }
    
    @Test
    void testToStringSuccess() {
        CreateInstanceResult result = new CreateInstanceResult(true, "lighthouse-abc", null);
        String str = result.toString();
        
        assertTrue(str.contains("success=true"));
        assertTrue(str.contains("lighthouse-abc"));
    }
    
    @Test
    void testToStringFailure() {
        CreateInstanceResult result = new CreateInstanceResult(false, null, "Network error");
        String str = result.toString();
        
        assertTrue(str.contains("success=false"));
        assertTrue(str.contains("Network error"));
    }
}
