package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class TeamResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 6159495528248785522L;

	private List<TeamCombinedVO> teamList;

	private TeamVO data;

	private TeamRequest teamRequest;

}
