package com.automation.exceptions;

/**
 * Custom exception class for automation framework
 * Provides detailed error information and context for automation failures
 */
public class AutomationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private String errorCode;
    private String context;
    private String actionPerformed;

    /**
     * Default constructor
     */
    public AutomationException() {
        super();
    }

    /**
     * Constructor with message
     */
    public AutomationException(String message) {
        super(message);
    }

    /**
     * Constructor with message and cause
     */
    public AutomationException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructor with cause
     */
    public AutomationException(Throwable cause) {
        super(cause);
    }

    /**
     * Constructor with detailed information
     */
    public AutomationException(String message, String errorCode, String context) {
        super(message);
        this.errorCode = errorCode;
        this.context = context;
    }

    /**
     * Constructor with detailed information and cause
     */
    public AutomationException(String message, Throwable cause, String errorCode, String context) {
        super(message, cause);
        this.errorCode = errorCode;
        this.context = context;
    }

    /**
     * Constructor with full details
     */
    public AutomationException(String message, Throwable cause, String errorCode, String context, String actionPerformed) {
        super(message, cause);
        this.errorCode = errorCode;
        this.context = context;
        this.actionPerformed = actionPerformed;
    }

    /**
     * Get error code
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * Set error code
     */
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    /**
     * Get context information
     */
    public String getContext() {
        return context;
    }

    /**
     * Set context information
     */
    public void setContext(String context) {
        this.context = context;
    }

    /**
     * Get action that was being performed when exception occurred
     */
    public String getActionPerformed() {
        return actionPerformed;
    }

    /**
     * Set action that was being performed
     */
    public void setActionPerformed(String actionPerformed) {
        this.actionPerformed = actionPerformed;
    }

    /**
     * Get detailed error message including all context
     */
    public String getDetailedMessage() {
        StringBuilder detailedMessage = new StringBuilder();

        detailedMessage.append("Automation Exception: ").append(getMessage());

        if (errorCode != null && !errorCode.isEmpty()) {
            detailedMessage.append(" [Error Code: ").append(errorCode).append("]");
        }

        if (actionPerformed != null && !actionPerformed.isEmpty()) {
            detailedMessage.append(" [Action: ").append(actionPerformed).append("]");
        }

        if (context != null && !context.isEmpty()) {
            detailedMessage.append(" [Context: ").append(context).append("]");
        }

        if (getCause() != null) {
            detailedMessage.append(" [Root Cause: ").append(getCause().getMessage()).append("]");
        }

        return detailedMessage.toString();
    }

    @Override
    public String toString() {
        return getDetailedMessage();
    }
}