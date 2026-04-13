package com.mars.tenantmanager.events;

import com.mars.tenantmanager.contract.ProjectEventVO;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;

@Getter
@Setter
public class ProjectEvent extends BaseEvent {

	@Serial
	private static final long serialVersionUID = -6324269966975911183L;

	private ProjectEventVO dataObject;

}
