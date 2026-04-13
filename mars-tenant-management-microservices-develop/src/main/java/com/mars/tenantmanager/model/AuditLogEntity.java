package com.mars.tenantmanager.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Generated;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime;

@Entity
@Table(name = "AUDIT_LOG")
@Generated
@Getter
@Setter
public class AuditLogEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "AUDIT_LOG_ID")
	private Long auditLogId;

	@Column(name = "AUDIT_EVENT_TYPE")
	private String auditEventType;

	@Column(name = "AUDIT_ACTION_TYPE")
	private String auditActionType;

	@Column(name = "PROJECT_NAME")
	private String projectName;

	@Column(name = "CLIENT_IP_ADDRESS")
	private String clientIPAddress;

	@Column(name = "DATA")
	private String data;

	@Column(name = "ACTIONED_ON")
	private ZonedDateTime actionedOn;

	@Column(name = "ACTIONED_BY")
	private String actionedBy;

}
