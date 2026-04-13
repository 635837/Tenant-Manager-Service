package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;

@Data
public class ProjectContactEventVO implements Serializable {

	@Serial
	private static final long serialVersionUID = 8228156116613745121L;

	private Long projectContactId;

	private Long projectId;

	private String projectRole;

	private String contactFirstName;

	private String contactLastName;

	private String contactMiddleName;

	private String contactPhoneNumber;

	private String contactEmail;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private ZonedDateTime effectiveStartDate;

	private ZonedDateTime effectiveEndDate;

	private String correlationId;

	private String uiid;

}
