package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

@SuppressWarnings("rawtypes")
@EqualsAndHashCode(callSuper = false)
@Data
public class ProjectBaseResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 2372701664275468036L;

	private List<ProjectList> listProjects;

	private Map accessToken;

}
