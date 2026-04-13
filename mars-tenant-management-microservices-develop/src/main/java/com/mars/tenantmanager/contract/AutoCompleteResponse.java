package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class AutoCompleteResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 1L;

	private List<TeamUserAutoCompleteResponse> teamUserAutoCompleteResponse;

}
