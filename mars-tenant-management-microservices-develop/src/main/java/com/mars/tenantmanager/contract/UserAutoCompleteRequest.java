package com.mars.tenantmanager.contract;

import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
public class UserAutoCompleteRequest implements Serializable {

	@Serial
	private static final long serialVersionUID = -9144673437206980699L;

	private String createdBy;

	private String maximusId;

	private long projectId;

	private String userStatus;

}
