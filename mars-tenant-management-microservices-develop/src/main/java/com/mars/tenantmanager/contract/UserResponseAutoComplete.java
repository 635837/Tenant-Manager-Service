package com.mars.tenantmanager.contract;

import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
public class UserResponseAutoComplete implements Serializable {

	@Serial
	private static final long serialVersionUID = 122806052147247941L;

	private String createdBy;

	private Long userId;

	private String maximusId;

}
