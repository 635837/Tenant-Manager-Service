package com.maximus.mars.api.contract.link;

import java.time.ZonedDateTime;

import lombok.Data;
import lombok.Generated;

@Data
@Generated
public class LinkPayload {

	private Long internalRefId;

	private Long externalRefId;

	private String internalRefType;

	private String externalRefType;

	private ZonedDateTime effectiveStartDate;

	private ZonedDateTime effectiveEndDate;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

}
