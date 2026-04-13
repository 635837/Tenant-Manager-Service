package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
public class UserProjectRoleResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 4004315300268175696L;

	private StaffUserResponse user;

}
