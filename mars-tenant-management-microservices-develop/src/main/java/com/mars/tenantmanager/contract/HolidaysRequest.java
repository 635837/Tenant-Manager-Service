package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.List;

@Data
public class HolidaysRequest implements Serializable {

	@Serial
	private static final long serialVersionUID = 2839627387834858564L;

	private String holidayYear;

	private String period;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private List<HolidayDetails> holidaysList;

	private Long projectId;

	private String correlationId;

	private String uiid;

}
