package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
public class ProjectInfoResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 4744195643188530235L;

	private ProjectVO project;

}
