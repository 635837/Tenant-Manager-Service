package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = false)
public class TMUserResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = -3919179546257122039L;

	private Map<Long, StaffVO> users;

}
