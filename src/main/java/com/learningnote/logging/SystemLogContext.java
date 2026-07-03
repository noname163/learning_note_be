package com.learningnote.logging;

public final class SystemLogContext {
    public static final String START_TIME_ATTR = "systemLog.startTimeMs";
    public static final String FUNCTION_NAME_ATTR = "systemLog.functionName";
    public static final String OBJECT_ID_ATTR = "systemLog.objectId";
    public static final String ERROR_LOGGED_ATTR = "systemLog.errorLogged";

    private SystemLogContext() {
    }
}
