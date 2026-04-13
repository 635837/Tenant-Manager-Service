package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class UserDetails implements Serializable {

	@Serial
	private static final long serialVersionUID = -7066946842392631405L;

	private String firstName;
	private String lastName;
	private Long userId;
	private Long projectId;
	private String accountType;
	private String maxId;

	public UserDetails() {
		super();
	}

	public UserDetails(String firstName, String lastName, Long userId, Long projectId, String accountType,
			String maxId) {
		super();
		this.firstName = firstName;
		this.lastName = lastName;
		this.userId = userId;
		this.projectId = projectId;
		this.accountType = accountType;
		this.maxId = maxId;
	}

}
