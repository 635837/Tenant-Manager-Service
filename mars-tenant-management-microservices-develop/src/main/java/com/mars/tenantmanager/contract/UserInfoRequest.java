package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class UserInfoRequest implements Serializable {

	@Serial
	private static final long serialVersionUID = 5257246176497479838L;

	private String projectName;

	private String firstName;

	private Long userId;

}
