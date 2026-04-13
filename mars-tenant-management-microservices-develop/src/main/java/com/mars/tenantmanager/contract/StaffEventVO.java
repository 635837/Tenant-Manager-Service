package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;

@Data
public class StaffEventVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -5237158873539162553L;

	private Long staffId;

	private String firstName;

	private String lastName;

	private String middleName;

	private String isMaximusInternalEmployee;

	private String email;

	private String maxId;

	private String correlationId;

	private String password;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private String uiid;

	private ZonedDateTime startDate;

	private ZonedDateTime endDate;

}
