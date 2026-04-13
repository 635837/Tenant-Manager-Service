package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class UserStaffCombinedVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -2825063846352156876L;

	private Long staffId;

	private Long userId;

	private Long projectId;

	private String accountType;

	private String userStatus;

	private String firstName;

	private String lastName;

	private String middleName;

	private String email;

	private String maxId;

	private Boolean supervisorFlag;

	private TeamUserVO teamUSer;

	public UserStaffCombinedVO(Long staffId, Long userId, Long projectId, String accountType, String userStatus,
			String firstName, String lastName, String middleName, String email, String maxId) {
		super();
		this.staffId = staffId;
		this.userId = userId;
		this.projectId = projectId;
		this.accountType = accountType;
		this.userStatus = userStatus;
		this.firstName = firstName;
		this.lastName = lastName;
		this.middleName = middleName;
		this.email = email;
		this.maxId = maxId;
	}

	public UserStaffCombinedVO() {
		// empty default constructor
	}

}
