package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.TeamRequest;
import com.mars.tenantmanager.contract.TeamResponse;
import com.mars.tenantmanager.contract.TeamsIdNamesResponse;

public interface TeamService {

	TeamResponse getTeamByBusinessUnit(Long businessUnitId);

	TeamResponse getTeamsByProjectAndBusinessUnit(Long projectId, Long businessUnitId);

	TeamResponse createTeam(TeamRequest teamVO, String traceId);

	TeamsIdNamesResponse getTeamIdsByUserId(Long userId);

}
