package com.openclaw.tat;

import com.tencentcloudapi.tat.v20201028.TatClient;
import com.tencentcloudapi.tat.v20201028.models.*;
import com.tencentcloudapi.lighthouse.v20200309.LighthouseClient;
import com.tencentcloudapi.lighthouse.v20200309.models.*;
import com.tencentcloudapi.core.Credential;
import com.tencentcloudapi.core.profile.ClientProfile;
import com.tencentcloudapi.core.profile.HttpProfile;
import com.google.gson.Gson;

import java.util.Base64;
import java.util.function.Consumer;

/**
 * Tencent Cloud TAT API Client for OpenClaw Management
 * 
 * Usage:
 * <pre>
 * OpenClawTatClient client = OpenClawTatClient.builder()
 *     .secretId("your-secret-id")
 *     .secretKey("your-secret-key")
 *     .region("ap-guangzhou")
 *     .instanceId("lighthouse-xxxxx")
 *     .build();
 * 
 * // Execute command
 * CommandResult result = client.executeCommand("openclaw status");
 * System.out.println(result.getOutput());
 * 
 * // Or with callback
 * client.executeCommandAsync("openclaw status", result -&gt; {
 *     System.out.println(result.getOutput());
 * });
 * </pre>
 */
public class OpenClawTatClient {
    
    private final TatClient tatClient;
    private final LighthouseClient lighthouseClient;
    private final String region;
    private final String defaultInstanceId;
    private final Gson gson = new Gson();
    
    private OpenClawTatClient(Builder builder) {
        Credential credential = new Credential(builder.secretId, builder.secretKey);
        
        // TAT Client
        HttpProfile tatHttpProfile = new HttpProfile();
        tatHttpProfile.setEndpoint("tat.tencentcloudapi.com");
        
        ClientProfile tatClientProfile = new ClientProfile();
        tatClientProfile.setHttpProfile(tatHttpProfile);
        
        this.tatClient = new TatClient(credential, builder.region, tatClientProfile);
        
        // Lighthouse Client
        HttpProfile lhHttpProfile = new HttpProfile();
        lhHttpProfile.setEndpoint("lighthouse.tencentcloudapi.com");
        
        ClientProfile lhClientProfile = new ClientProfile();
        lhClientProfile.setHttpProfile(lhHttpProfile);
        
        this.lighthouseClient = new LighthouseClient(credential, builder.region, lhClientProfile);
        
        this.region = builder.region;
        this.defaultInstanceId = builder.instanceId;
    }
    
    // ==================== OpenClaw Operations ====================
    
    /**
     * Execute a command on the OpenClaw instance
     * 
     * @param command Shell command to execute
     * @return CommandResult containing output and status
     */
    public CommandResult executeCommand(String command) {
        return executeCommand(defaultInstanceId, command, 60);
    }
    
    /**
     * Execute a command on the specified instance
     * 
     * @param instanceId Target instance ID
     * @param command Shell command to execute
     * @return CommandResult containing output and status
     */
    public CommandResult executeCommand(String instanceId, String command) {
        return executeCommand(instanceId, command, 60);
    }
    
    /**
     * Execute a command with custom timeout
     * 
     * @param command Shell command to execute
     * @param timeoutSeconds Timeout in seconds
     * @return CommandResult containing output and status
     */
    public CommandResult executeCommand(String command, int timeoutSeconds) {
        return executeCommand(defaultInstanceId, command, timeoutSeconds);
    }
    
    /**
     * Execute a command on specified instance with custom timeout
     * 
     * @param instanceId Target instance ID
     * @param command Shell command to execute
     * @param timeoutSeconds Timeout in seconds
     * @return CommandResult containing output and status
     */
    public CommandResult executeCommand(String instanceId, String command, int timeoutSeconds) {
        try {
            String encodedCommand = Base64.getEncoder().encodeToString(command.getBytes("UTF-8"));
            
            RunCommandRequest request = new RunCommandRequest();
            request.setInstanceIds(new String[]{instanceId});
            request.setCommandType("SHELL");
            request.setContent(encodedCommand);
            request.setTimeout(timeoutSeconds);
            
            RunCommandResponse response = tatClient.RunCommand(request);
            String invocationId = response.getInvocationId();
            
            // Wait for result
            return waitForResult(instanceId, invocationId, timeoutSeconds);
            
        } catch (Exception e) {
            return CommandResult.error(e.getMessage());
        }
    }
    
    /**
     * Execute a command asynchronously with callback
     * 
     * @param command Shell command to execute
     * @param callback Callback to receive result
     */
    public void executeCommandAsync(String command, Consumer<CommandResult> callback) {
        executeCommandAsync(defaultInstanceId, command, 60, callback);
    }
    
    /**
     * Execute a command asynchronously on specified instance
     * 
     * @param instanceId Target instance ID
     * @param command Shell command to execute
     * @param callback Callback to receive result
     */
    public void executeCommandAsync(String instanceId, String command, Consumer<CommandResult> callback) {
        executeCommandAsync(instanceId, command, 60, callback);
    }
    
    /**
     * Execute a command asynchronously with custom timeout
     * 
     * @param command Shell command to execute
     * @param timeoutSeconds Timeout in seconds
     * @param callback Callback to receive result
     */
    public void executeCommandAsync(String command, int timeoutSeconds, Consumer<CommandResult> callback) {
        executeCommandAsync(defaultInstanceId, command, timeoutSeconds, callback);
    }
    
    /**
     * Execute a command asynchronously on specified instance with custom timeout
     * 
     * @param instanceId Target instance ID
     * @param command Shell command to execute
     * @param timeoutSeconds Timeout in seconds
     * @param callback Callback to receive result
     */
    public void executeCommandAsync(String instanceId, String command, int timeoutSeconds, Consumer<CommandResult> callback) {
        new Thread(() -> {
            CommandResult result = executeCommand(instanceId, command, timeoutSeconds);
            callback.accept(result);
        }).start();
    }
    
    /**
     * Wait for command execution result
     */
    private CommandResult waitForResult(String instanceId, String invocationId, int timeoutSeconds) {
        int maxAttempts = timeoutSeconds * 2;
        int attempt = 0;
        
        while (attempt < maxAttempts) {
            try {
                Thread.sleep(500);
                attempt++;
                
                DescribeInvocationTasksRequest request = new DescribeInvocationTasksRequest();
                Filter filter = new Filter();
                filter.setName("invocation-id");
                filter.setValues(new String[]{invocationId});
                request.setFilters(new Filter[]{filter});
                request.setHideOutput(false);
                
                DescribeInvocationTasksResponse response = tatClient.DescribeInvocationTasks(request);
                
                if (response.getInvocationTaskSet() != null && response.getInvocationTaskSet().length > 0) {
                    InvocationTask task = response.getInvocationTaskSet()[0];
                    String status = task.getTaskStatus();
                    
                    if ("SUCCESS".equals(status) || "FAILED".equals(status)) {
                        String output = "";
                        int exitCode = -1;
                        
                        if (task.getTaskResult() != null) {
                            if (task.getTaskResult().getOutput() != null) {
                                output = new String(Base64.getDecoder().decode(task.getTaskResult().getOutput()), "UTF-8");
                            }
                            exitCode = task.getTaskResult().getExitCode() != null ? task.getTaskResult().getExitCode() : -1;
                        }
                        
                        return new CommandResult(status, output, exitCode, invocationId);
                    }
                }
            } catch (Exception e) {
                return CommandResult.error(e.getMessage());
            }
        }
        
        return CommandResult.error("Command execution timeout");
    }
    
    // ==================== OpenClaw Convenience Methods ====================
    
    /**
     * Get OpenClaw status
     * 
     * @return CommandResult containing status output
     */
    public CommandResult getStatus() {
        return executeCommand("openclaw status");
    }
    
    /**
     * Get OpenClaw configuration
     * 
     * @return CommandResult containing config output
     */
    public CommandResult getConfig() {
        return executeCommand("cat /root/.openclaw/openclaw.json");
    }
    
    /**
     * Restart OpenClaw Gateway
     * 
     * @return CommandResult containing operation result
     */
    public CommandResult restartGateway() {
        return executeCommand("openclaw gateway restart", 120);
    }
    
    /**
     * Get OpenClaw logs
     * 
     * @param lines Number of lines to fetch
     * @return CommandResult containing log output
     */
    public CommandResult getLogs(int lines) {
        return executeCommand("openclaw logs --lines " + lines);
    }
    
    /**
     * List cron jobs
     * 
     * @return CommandResult containing cron list
     */
    public CommandResult listCronJobs() {
        return executeCommand("openclaw cron list");
    }
    
    /**
     * Update OpenClaw configuration
     * 
     * @param jsonPath JSON path to update (e.g., ".agents.defaults.model.primary")
     * @param value New value (as JSON string)
     * @return CommandResult containing operation result
     */
    public CommandResult updateConfig(String jsonPath, String value) {
        String command = String.format(
            "jq '%s = %s' /root/.openclaw/openclaw.json > /tmp/openclaw.json.tmp && " +
            "mv /tmp/openclaw.json.tmp /root/.openclaw/openclaw.json",
            jsonPath, value
        );
        return executeCommand(command);
    }
    
    // ==================== Lighthouse Instance Management ====================
    
    /**
     * Create a new Lighthouse instance
     * 
     * @param instanceName Instance name
     * @param instanceChargeType Charge type (POSTPAID_BY_HOUR or PACKAGE)
     * @param zoneId Availability zone
     * @return Instance creation result with new instance ID
     */
    public CreateInstanceResult createInstance(String instanceName, String instanceChargeType, String zoneId) {
        try {
            CreateInstancesRequest request = new CreateInstancesRequest();
            request.setInstanceName(instanceName);
            request.setInstanceChargeType(instanceChargeType);
            
            if (zoneId != null && !zoneId.isEmpty()) {
                request.setZone(zoneId);
            }
            
            CreateInstancesResponse response = lighthouseClient.CreateInstances(request);
            
            if (response.getInstanceIdSet() != null && response.getInstanceIdSet().length > 0) {
                String instanceId = response.getInstanceIdSet()[0];
                return new CreateInstanceResult(true, instanceId, null);
            }
            
            return new CreateInstanceResult(false, null, "No instance ID returned");
            
        } catch (Exception e) {
            return new CreateInstanceResult(false, null, e.getMessage());
        }
    }
    
    /**
     * Create instance and install OpenClaw automatically
     * 
     * @param instanceName Instance name
     * @param instanceChargeType Charge type
     * @param zoneId Availability zone
     * @return CommandResult containing installation result
     */
    public CreateInstanceResult createInstanceWithOpenClaw(String instanceName, String instanceChargeType, String zoneId) {
        CreateInstanceResult createResult = createInstance(instanceName, instanceChargeType, zoneId);
        
        if (!createResult.isSuccess()) {
            return createResult;
        }
        
        // Wait for instance to be running
        try {
            waitForInstanceRunning(createResult.getInstanceId());
            
            // Install OpenClaw
            String installCommand = Base64.getEncoder().encodeToString(
                "curl -sSL https://get.openclaw.ai | sh".getBytes("UTF-8")
            );
            
            RunCommandRequest request = new RunCommandRequest();
            request.setInstanceIds(new String[]{createResult.getInstanceId()});
            request.setCommandType("SHELL");
            request.setContent(installCommand);
            request.setTimeout(300);
            
            tatClient.RunCommand(request);
            
            return new CreateInstanceResult(true, createResult.getInstanceId(), null);
            
        } catch (Exception e) {
            return new CreateInstanceResult(false, createResult.getInstanceId(), e.getMessage());
        }
    }
    
    /**
     * Wait for instance to be running
     */
    private void waitForInstanceRunning(String instanceId) throws Exception {
        int maxAttempts = 60;
        int attempt = 0;
        
        while (attempt < maxAttempts) {
            Thread.sleep(5000);
            attempt++;
            
            DescribeInstancesRequest request = new DescribeInstancesRequest();
            request.setInstanceIds(new String[]{instanceId});
            
            DescribeInstancesResponse response = lighthouseClient.DescribeInstances(request);
            
            if (response.getInstanceSet() != null && response.getInstanceSet().length > 0) {
                LighthouseInstance instance = response.getInstanceSet()[0];
                if ("RUNNING".equals(instance.getInstanceState())) {
                    return;
                }
            }
        }
        
        throw new Exception("Instance ready timeout");
    }
    
    /**
     * List all Lighthouse instances
     * 
     * @return Array of instance information
     */
    public LighthouseInstanceInfo[] listInstances() {
        try {
            DescribeInstancesRequest request = new DescribeInstancesRequest();
            DescribeInstancesResponse response = lighthouseClient.DescribeInstances(request);
            
            if (response.getInstanceSet() != null) {
                LighthouseInstanceInfo[] infos = new LighthouseInstanceInfo[response.getInstanceSet().length];
                
                for (int i = 0; i < response.getInstanceSet().length; i++) {
                    LighthouseInstance inst = response.getInstanceSet()[i];
                    infos[i] = new LighthouseInstanceInfo(
                        inst.getInstanceId(),
                        inst.getInstanceName(),
                        inst.getInstanceState(),
                        inst.getRegion(),
                        inst.getZone(),
                        inst.getPublicAddresses() != null && inst.getPublicAddresses().length > 0 
                            ? inst.getPublicAddresses()[0] : null,
                        inst.getCreatedTime(),
                        inst.getExpiredTime()
                    );
                }
                
                return infos;
            }
            
            return new LighthouseInstanceInfo[0];
            
        } catch (Exception e) {
            return new LighthouseInstanceInfo[0];
        }
    }
    
    /**
     * Start an instance
     * 
     * @param instanceId Instance ID to start
     * @return true if successful
     */
    public boolean startInstance(String instanceId) {
        try {
            StartInstancesRequest request = new StartInstancesRequest();
            request.setInstanceIds(new String[]{instanceId});
            lighthouseClient.StartInstances(request);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Stop an instance
     * 
     * @param instanceId Instance ID to stop
     * @return true if successful
     */
    public boolean stopInstance(String instanceId) {
        try {
            StopInstancesRequest request = new StopInstancesRequest();
            request.setInstanceIds(new String[]{instanceId});
            lighthouseClient.StopInstances(request);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Get client region
     */
    public String getRegion() {
        return region;
    }
    
    /**
     * Get default instance ID
     */
    public String getDefaultInstanceId() {
        return defaultInstanceId;
    }
    
    // ==================== Builder ====================
    
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private String secretId;
        private String secretKey;
        private String region = "ap-guangzhou";
        private String instanceId;
        
        public Builder secretId(String secretId) {
            this.secretId = secretId;
            return this;
        }
        
        public Builder secretKey(String secretKey) {
            this.secretKey = secretKey;
            return this;
        }
        
        public Builder region(String region) {
            this.region = region;
            return this;
        }
        
        public Builder instanceId(String instanceId) {
            this.instanceId = instanceId;
            return this;
        }
        
        public OpenClawTatClient build() {
            if (secretId == null || secretKey == null) {
                throw new IllegalArgumentException("secretId and secretKey are required");
            }
            return new OpenClawTatClient(this);
        }
    }
}
