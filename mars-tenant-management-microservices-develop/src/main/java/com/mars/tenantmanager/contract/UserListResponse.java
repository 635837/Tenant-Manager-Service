package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class UserListResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = -2520686431991694998L;

	private List<User> users;

	private List<String> teamNames;

	private List<String> businessNames;

}
