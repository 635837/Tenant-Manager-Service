package com.mars.tenantmanager.contract;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProjectEndpointsResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = -5931398628264534570L;

	private List<ProjectEndpointsVO> projectEndpoints;

	private Long roleId;

	private Long projectId;

	private String token;

	private Map<String, List<EndpointPermission>> endPoints;

}
