package com.mars.tenantmanager.events;

import com.mars.tenantmanager.contract.BusinessUnitVO;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;

@Getter
@Setter
public class BusinessEvent extends BaseEvent {

	@Serial
	private static final long serialVersionUID = -6324269966975911183L;

	private BusinessUnitVO dataObject;

}
