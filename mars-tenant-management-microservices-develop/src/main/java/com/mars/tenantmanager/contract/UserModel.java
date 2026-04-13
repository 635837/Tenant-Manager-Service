package com.mars.tenantmanager.contract;

import java.io.Serial;
import java.io.Serializable;

import lombok.Data;

@Data
public class UserModel implements Serializable {

	@Serial
	private static final long serialVersionUID = 8393330428865465082L;

	private Long userId;

	private Long staffId;

	private String firstName;

	private String lastName;

	private String emailAddress;

}
