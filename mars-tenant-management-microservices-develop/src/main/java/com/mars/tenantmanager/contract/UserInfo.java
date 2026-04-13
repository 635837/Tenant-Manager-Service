package com.mars.tenantmanager.contract;

import lombok.Data;
import lombok.Generated;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@Generated
public class UserInfo implements Serializable {

	@Serial
	private static final long serialVersionUID = 49202575139085811L;

	private Long projectId;

	private Long staffId;

	private Long userId;

	private String firstName;

	private String projectName;

	private String lastName;

	private String middleName;

	private String maxId;

	private String email;

	private List<UserProjectRoleInfo> userProjectRoleInfo;

	public UserInfo() {

	}

	public UserInfo(Long projectId, Long staffId, Long userId, String firstName, String projectName, String lastName) {

		this.projectId = projectId;
		this.staffId = staffId;
		this.userId = userId;
		this.firstName = firstName;
		this.projectName = projectName;
		this.lastName = lastName;
	}

	public UserInfo(Long projectId, Long staffId, Long userId, String firstName, String lastName, String middleName, // NOSONAR
			String maxId, String email) {

		this.projectId = projectId;
		this.staffId = staffId;
		this.userId = userId;
		this.firstName = firstName;
		this.lastName = lastName;
		this.middleName = middleName;
		this.maxId = maxId;
		this.email = email;
	}

}
