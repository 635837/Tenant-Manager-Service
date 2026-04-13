package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

@Data
public class HolidayDetails implements Serializable {

	@Serial
	private static final long serialVersionUID = 1L;

	private Long holidayId;

	private String holidayName;

	private boolean excludeForTaskInd;

	private LocalDate holidayDate;

	private boolean excludeForSrInd;

}
