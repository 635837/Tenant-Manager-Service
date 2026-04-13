package com.mars.tenantmanager.contract;

import com.mars.tenantmanager.model.ProjectEntity;
import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = false)
public class ProjectSaveResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = -3454317964563770512L;

	private ProjectEntity project;

	private String message;

}
