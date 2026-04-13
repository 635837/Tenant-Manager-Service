package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.List;

@Data
public class StaffVO implements Serializable {

	@Serial
	private static final long serialVersionUID = 1936575014991143001L;

	private Long staffId;

	private String firstName;

	private String lastName;

	private String middleName;

	private String isMaximusInternalEmployee;

	private String email;

	private String maxId;

	private User user;

	private String correlationId;

	private Long projectId;

	private String password;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private String uiid;

	private ZonedDateTime startDate;

	private ZonedDateTime endDate;

	private List<UserProjectRole> userProjectRole;

}
