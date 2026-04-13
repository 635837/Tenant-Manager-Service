package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
public class StaffResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 7364472862805716309L;

	private StaffVO staff;

	private User user;

}
