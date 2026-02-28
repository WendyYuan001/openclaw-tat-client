package com.openclaw.tat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for CommandResult
 */
class CommandResultTest {

    @Test
    void testSuccessResult() {
        CommandResult result = CommandResult.success("test output");
        
        assertTrue(result.isSuccess());
        assertEquals("SUCCESS", result.getStatus());
        assertEquals("test output", result.getOutput());
        assertEquals(0, result.getExitCode());
        assertNull(result.getError());
    }
    
    @Test
    void testSuccessWithExitCode() {
        CommandResult result = CommandResult.success("output", 5);
        
        assertTrue(result.isSuccess());
        assertEquals(5, result.getExitCode());
    }
    
    @Test
    void testSuccessWithInvocationId() {
        CommandResult result = CommandResult.success("output", 0, "inv-12345");
        
        assertTrue(result.isSuccess());
        assertEquals("inv-12345", result.getInvocationId());
    }
    
    @Test
    void testErrorResult() {
        CommandResult result = CommandResult.error("Something went wrong");
        
        assertFalse(result.isSuccess());
        assertEquals("ERROR", result.getStatus());
        assertEquals("Something went wrong", result.getError());
        assertNull(result.getOutput());
        assertEquals(-1, result.getExitCode());
    }
    
    @Test
    void testFailedResultWithNonZeroExitCode() {
        // Simulate a failed command result (status SUCCESS but exitCode != 0)
        CommandResult result = new CommandResult("SUCCESS", "error message", 1, "inv-123");
        
        // This is actually considered failed because exitCode != 0
        assertFalse(result.isSuccess());
        assertEquals(1, result.getExitCode());
    }
    
    @Test
    void testToString() {
        CommandResult successResult = CommandResult.success("hello");
        assertTrue(successResult.toString().contains("SUCCESS"));
        
        CommandResult errorResult = CommandResult.error("fail");
        assertTrue(errorResult.toString().contains("ERROR"));
    }
}
