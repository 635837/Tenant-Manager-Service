package com.mars.tenantmanager.contract;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
public class ProjectList implements Serializable {

	@Serial
	private static final long serialVersionUID = -1106486144768634346L;

	private String projectName;

	private Long projectId;

	private UserInfo userInfo;

	public ProjectList(String projectName, Long projectId) {

		this.projectName = projectName;
		this.projectId = projectId;
	}

	@Override
	public String toString() {

		return "ProjectList [projectName=" + projectName + ", projectId=" + projectId + "]";
	}

}
