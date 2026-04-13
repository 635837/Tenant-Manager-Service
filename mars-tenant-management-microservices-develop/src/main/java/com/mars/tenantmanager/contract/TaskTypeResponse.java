package com.mars.tenantmanager.contract;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.maximus.mars.contract.BaseResponse;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class TaskTypeResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 418875245025799889L;

	private List<Map<String, Object>> taskTypeList;

}
