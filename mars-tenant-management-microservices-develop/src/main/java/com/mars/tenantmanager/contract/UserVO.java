package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

@Data
public class UserVO implements Serializable {

	@Serial
	private static final long serialVersionUID = 4190347111312046763L;

	private Long staffId;

	private String firstName;

	private String lastName;

	private String middleName;

	private String isMaximusInternalEmployee;

	private String email;

	private String maxId;

	private String correlationId;

	private Long projectId;

	private String password;

	private List<User> usersList;

	private ZonedDateTime createdOn;

	private String applicationType;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private LocalDate loginExpiryDate;

}
