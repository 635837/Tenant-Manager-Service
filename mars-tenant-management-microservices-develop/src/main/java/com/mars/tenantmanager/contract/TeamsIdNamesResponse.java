package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class TeamsIdNamesResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = -6875736182125079231L;

	private List<TeamsIdNamesInfo> data;

}
