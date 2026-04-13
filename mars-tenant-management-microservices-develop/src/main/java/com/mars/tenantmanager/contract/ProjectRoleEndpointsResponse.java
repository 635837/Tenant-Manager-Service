package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = false)
public class ProjectRoleEndpointsResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = -7024272807840176899L;

	private Map<Long, Map<String, List<EndpointPermission>>> projectRoleEndpointsMap;

}
