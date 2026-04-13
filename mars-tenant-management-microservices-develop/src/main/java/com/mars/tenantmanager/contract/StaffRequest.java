package com.mars.tenantmanager.contract;

import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
public class StaffRequest implements Serializable {

	@Serial
	private static final long serialVersionUID = 2249836428803160609L;

	private StaffVO staff;

}
