package com.mars.tenantmanager.contract;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import lombok.Data;

@Data
public class TeamUser implements Serializable {

	@Serial
	private static final long serialVersionUID = -8445306729884623039L;

	private Long teamId;

	private String teamName;

	private List<UserModel> teamMembers;

	public TeamUser(Long teamId, String teamName) {

		this.teamId = teamId;
		this.teamName = teamName;
	}

	public void addUser(UserModel user) {

		if (Objects.isNull(this.teamMembers)) {

			this.teamMembers = new ArrayList<>();
			teamMembers.add(user);

		} else {

			this.teamMembers.add(user);
		}
	}

}
