package com.mars.tenantmanager.contract;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

@Data
@NoArgsConstructor
public class TeamUserDetails implements Serializable {

	@Serial
	private static final long serialVersionUID = -7066946842392631405L;

	private String firstName;

	private String lastName;

	private Long userId;

	private Long teamId;

	private String teamName;

	private String email;

	private Long staffId;

	public TeamUserDetails(String firstName, String lastName, Long userId, Long teamId, String teamName,
			String email, Long staffId) {

		this.firstName = firstName;
		this.lastName = lastName;
		this.userId = userId;
		this.teamId = teamId;
		this.teamName = teamName;
		this.email = email;
		this.staffId = staffId;
	}
}
