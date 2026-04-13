package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;

@Data
public class DisplayLabelVO implements Serializable {

	@Serial
	private static final long serialVersionUID = 1L;

	private Long displayLabelId;

	private Long sectionId;

	private Long fieldId;

	private String languageCode;

	private String value;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private String additionalLabel;

}
