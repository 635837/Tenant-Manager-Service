package com.mars.tenantmanager.contract;

import com.mars.tenantmanager.model.StaffEntity;
import com.mars.tenantmanager.model.UserEntity;
import com.maximus.mars.contract.BaseResponse;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
public class StaffSaveResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 8648160398956303032L;

	private StaffEntity staff;

	private UserEntity user;

}
