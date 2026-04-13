package com.mars.tenantmanager.events;

import com.mars.tenantmanager.contract.TeamUserVO;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
public class TeamUserEvent extends BaseEvent implements Serializable {

	@Serial
	private static final long serialVersionUID = -6324269966975911183L;

	private TeamUserVO dataObject;

}
