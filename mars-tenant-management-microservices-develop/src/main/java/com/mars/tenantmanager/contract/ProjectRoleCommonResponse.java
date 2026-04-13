package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class ProjectRoleCommonResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = -1128680418683707866L;

	private List<ProjectRoleResponse> projectRoles;

}
