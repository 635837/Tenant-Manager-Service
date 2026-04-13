package com.mars.tenantmanager.contract;

import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class TeamUserSaveRequest implements Serializable {

	@Serial
	private static final long serialVersionUID = 7995720347676958732L;

	private List<TeamUserVO> teamUserVO;

}
