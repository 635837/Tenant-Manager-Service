package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class RefreshResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 6044577172629199612L;

	private List<String> data;

}
