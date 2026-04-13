package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;

@Data
public class LinkLibraryPayloadVo implements Serializable {

	@Serial
	private static final long serialVersionUID = -8998584276085303937L;

	private Long internalId;

	private String internalRefType;

	private String externalRefType;

	private Long externalId;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private ZonedDateTime effectiveStartDate;

	private ZonedDateTime effectiveEndDate;

}
