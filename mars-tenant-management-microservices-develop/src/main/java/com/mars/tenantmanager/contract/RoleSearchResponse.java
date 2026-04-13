package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Page;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
public class RoleSearchResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 603861313274647590L;

	private Page<ProjectRoleResponse> roleList;

}
