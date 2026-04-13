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
public class ProjectRoleEndpointResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 3780035401397253108L;

	private Long projectRoleId;

	private Long projectId;

	private Map<String, List<EndpointPermission>> endpointsMap;

}
