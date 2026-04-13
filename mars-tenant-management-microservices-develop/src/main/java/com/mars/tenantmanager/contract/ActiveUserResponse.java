package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class ActiveUserResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = -162751403889391010L;

	private List<CommonResponse> commonResponse;

	private List<CommonResponse> commonTeamResponse;

}
