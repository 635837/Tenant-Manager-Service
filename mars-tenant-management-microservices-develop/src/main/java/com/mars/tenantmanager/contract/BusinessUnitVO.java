package com.mars.tenantmanager.contract;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;

@Data
public class BusinessUnitVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -3980312002015527966L;

	private Long businessUnitId;

	private Long projectId;

	private String businessUnitName;

	private String description;

	private LocalDate effectiveStartDate;

	private LocalDate effectiveEndDate;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	@JsonInclude(Include.NON_NULL)
	private Map<String, List<Long>> tasks;

	private Long managerId;

}
