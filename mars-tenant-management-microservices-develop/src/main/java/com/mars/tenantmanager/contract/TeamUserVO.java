package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZonedDateTime;

@Data
public class TeamUserVO implements Serializable {

	@Serial
	private static final long serialVersionUID = 330681318192473620L;

	private Long teamUserId;

	private Long userId;

	private Long teamId;

	private LocalDate effectiveStartDate;

	private LocalDate effectiveEndDate;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private Boolean supervisorFlag;

}
