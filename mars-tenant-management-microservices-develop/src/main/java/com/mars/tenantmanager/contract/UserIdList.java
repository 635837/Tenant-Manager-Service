package com.mars.tenantmanager.contract;

import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class UserIdList implements Serializable {

	@Serial
	private static final long serialVersionUID = -4806599595820440436L;

	private List<Long> userList;

	private String correlationId;

	private String uiid;

}
