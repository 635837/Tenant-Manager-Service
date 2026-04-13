package com.mars.tenantmanager.contract;

import com.mars.tenantmanager.model.ProjectEntity;
import com.maximus.mars.contract.BaseResponse;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
public class ProjectDetailResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = -2827158548194222002L;

	private ProjectEntity projectDetail;

}
