package com.centreal.bodyswitch.common.audit;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuditLogEntry {
    
    @JsonProperty("timestamp")
    private String timestamp;
    
    @JsonProperty("action")
    private String action;
    
    @JsonProperty("action_description")
    private String actionDescription;
    
    @JsonProperty("entity_type")
    private String entityType;
    
    @JsonProperty("entity_id")
    private String entityId;
    
    @JsonProperty("admin_id")
    private String adminId;
    
    @JsonProperty("admin_name")
    private String adminName;
    
    @JsonProperty("details")
    private String details;
    
    @JsonProperty("ip_address")
    private String ipAddress;
}