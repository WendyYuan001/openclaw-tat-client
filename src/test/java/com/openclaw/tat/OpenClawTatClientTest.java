package com.openclaw.tat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for OpenClawTatClient builder and configuration
 */
class OpenClawTatClientTest {

    @Test
    void testBuilderWithAllParameters() {
        OpenClawTatClient client = OpenClawTatClient.builder()
            .secretId("test-secret-id")
            .secretKey("test-secret-key")
            .region("ap-shanghai")
            .instanceId("lighthouse-99999")
            .build();
        
        assertEquals("ap-shanghai", client.getRegion());
        assertEquals("lighthouse-99999", client.getDefaultInstanceId());
    }
    
    @Test
    void testBuilderWithDefaultRegion() {
        OpenClawTatClient client = OpenClawTatClient.builder()
            .secretId("test-id")
            .secretKey("test-key")
            .build();
        
        assertEquals("ap-guangzhou", client.getRegion());
    }
    
    @Test
    void testBuilderWithoutInstanceId() {
        OpenClawTatClient client = OpenClawTatClient.builder()
            .secretId("test-id")
            .secretKey("test-key")
            .build();
        
        assertNull(client.getDefaultInstanceId());
    }
    
    @Test
    void testBuilderThrowsExceptionForMissingSecretId() {
        assertThrows(IllegalArgumentException.class, () -> {
            OpenClawTatClient.builder()
                .secretKey("test-key")
                .build();
        });
    }
    
    @Test
    void testBuilderThrowsExceptionForMissingSecretKey() {
        assertThrows(IllegalArgumentException.class, () -> {
            OpenClawTatClient.builder()
                .secretId("test-id")
                .build();
        });
    }
    
    @Test
    void testBuilderThrowsExceptionForNullSecretId() {
        assertThrows(IllegalArgumentException.class, () -> {
            OpenClawTatClient.builder()
                .secretId(null)
                .secretKey("test-key")
                .build();
        });
    }
    
    @Test
    void testBuilderThrowsExceptionForNullSecretKey() {
        assertThrows(IllegalArgumentException.class, () -> {
            OpenClawTatClient.builder()
                .secretId("test-id")
                .secretKey(null)
                .build();
        });
    }
    
    @Test
    void testBuilderFluentInterface() {
        // Test that builder methods return this for fluent interface
        OpenClawTatClient client = OpenClawTatClient.builder()
            .secretId("id")
            .secretKey("key")
            .region("ap-beijing")
            .instanceId("lighthouse-111")
            .build();
        
        assertNotNull(client);
        assertEquals("ap-beijing", client.getRegion());
    }
}
