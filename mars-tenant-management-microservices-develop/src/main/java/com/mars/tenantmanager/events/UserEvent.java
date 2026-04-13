package com.mars.tenantmanager.events;

import com.mars.tenantmanager.contract.UserEventVO;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;

@Getter
@Setter
public class UserEvent extends BaseEvent {

	@Serial
	private static final long serialVersionUID = -7449943690209044388L;

	UserEventVO dataObject;

}
