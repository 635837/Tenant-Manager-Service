package com.mars.tenantmanager.contract;

import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
public class ProjectResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 2980053214535674140L;

	private ProjectStandaloneResponse projectRequest;

}
