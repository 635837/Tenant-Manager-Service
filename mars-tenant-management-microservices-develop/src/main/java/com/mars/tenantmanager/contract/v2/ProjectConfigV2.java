package com.mars.tenantmanager.contract.v2;

import com.mars.tenantmanager.contract.ProjectStandaloneResponse;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class ProjectConfigV2 implements Serializable {

	@Serial
	private static final long serialVersionUID = -8356939189367619303L;

	private ProjectStandaloneResponse project;

	private List<UIPageVO> pageV2;

}
