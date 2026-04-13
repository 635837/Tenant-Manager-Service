package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;

@Data
public class BusinessUnitListVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -6878109547151066957L;

	private Long businessUnitId;

	private Long projectId;

	private String businessUnitName;

	private String description;

	private ZonedDateTime effectiveStartDate;

	private ZonedDateTime effectiveEndDate;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private Map<String, List<Long>> tasks;

	private String businessUnitStatus;

}
