package com.mars.tenantmanager.events;

import com.mars.tenantmanager.contract.TeamRequest;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;

@Getter
@Setter
public class TeamEvent extends BaseEvent {

	@Serial
	private static final long serialVersionUID = -6324269966975911183L;

	private TeamRequest dataObject;

}
