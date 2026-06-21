package com.researchteam.common;

import org.slf4j.MDC;
import java.util.UUID;

public final class TraceIds {
    private TraceIds() {}
    public static String current() {
        String id = MDC.get("traceId");
        return id == null ? UUID.randomUUID().toString() : id;
    }
}

