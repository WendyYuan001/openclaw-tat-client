package com.openclaw.tat;

/**
 * Command execution result
 */
public class CommandResult {
    private final String status;
    private final String output;
    private final int exitCode;
    private final String invocationId;
    private final String error;
    
    private CommandResult(String status, String output, int exitCode, String invocationId) {
        this.status = status;
        this.output = output;
        this.exitCode = exitCode;
        this.invocationId = invocationId;
        this.error = null;
    }
    
    private CommandResult(String status, String output, int exitCode, String invocationId, String error) {
        this.status = status;
        this.output = output;
        this.exitCode = exitCode;
        this.invocationId = invocationId;
        this.error = error;
    }
    
    private CommandResult(String error) {
        this.status = "ERROR";
        this.output = null;
        this.exitCode = -1;
        this.invocationId = null;
        this.error = error;
    }
    
    public static CommandResult success(String output) {
        return new CommandResult("SUCCESS", output, 0, null);
    }
    
    public static CommandResult success(String output, int exitCode) {
        return new CommandResult("SUCCESS", output, exitCode, null);
    }
    
    public static CommandResult success(String output, int exitCode, String invocationId) {
        return new CommandResult("SUCCESS", output, exitCode, invocationId);
    }
    
    public static CommandResult error(String error) {
        return new CommandResult(error);
    }
    
    public boolean isSuccess() {
        return "SUCCESS".equals(status) && exitCode == 0;
    }
    
    public String getStatus() {
        return status;
    }
    
    public String getOutput() {
        return output;
    }
    
    public int getExitCode() {
        return exitCode;
    }
    
    public String getInvocationId() {
        return invocationId;
    }
    
    public String getError() {
        return error;
    }
    
    @Override
    public String toString() {
        if (error != null) {
            return "CommandResult{status=" + status + ", error=" + error + "}";
        }
        return "CommandResult{status=" + status + ", exitCode=" + exitCode + ", output=" + output + "}";
    }
}
