package com.mars.tenantmanager.contract;

import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class UserProjectRoleRequest implements Serializable {

	@Serial
	private static final long serialVersionUID = 8652026158176362967L;

	private List<UserProjectRoleVO> userProjectRoleVOList;

	private String status;

	private Long userId;

	@Override
	public String toString() {

		return "UserProjectRoleRequest [userProjectRoleVOList=" + userProjectRoleVOList + ", status=" + status + "]";
	}

}
