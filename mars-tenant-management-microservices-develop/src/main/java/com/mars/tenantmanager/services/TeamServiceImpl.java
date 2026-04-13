package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.TeamCombinedVO;
import com.mars.tenantmanager.contract.TeamRequest;
import com.mars.tenantmanager.contract.TeamResponse;
import com.mars.tenantmanager.contract.TeamUserVO;
import com.mars.tenantmanager.contract.TeamVO;
import com.mars.tenantmanager.contract.TeamsIdNamesInfo;
import com.mars.tenantmanager.contract.TeamsIdNamesResponse;
import com.mars.tenantmanager.contract.UserStaffCombinedVO;
import com.mars.tenantmanager.events.EventPublisher;
import com.mars.tenantmanager.model.TeamEntity;
import com.mars.tenantmanager.model.TeamUserEntity;
import com.mars.tenantmanager.repository.BusinessUnitRepository;
import com.mars.tenantmanager.repository.TeamRepository;
import com.mars.tenantmanager.repository.TeamUserRepository;
import com.mars.tenantmanager.repository.UserRepository;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.maximus.mars.contract.ErrorResponse;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class TeamServiceImpl implements TeamService {

	private final TeamRepository teamRepository;

	private final TeamUserRepository teamUserRepository;

	private final UserRepository userRepository;

	private final BusinessUnitRepository businessUnitRepository;

	private final TMDozerMapper mapper;

	private final EventPublisher eventPublisher;

	@Override
	@CacheEvict(cacheNames = { "teams" }, allEntries = true, cacheManager = "tenantUnawareCacheManager")
	public TeamResponse createTeam(TeamRequest teamRequest, String traceId) {

		TeamEntity teamEntity = new TeamEntity();
		TeamResponse teamResponse = new TeamResponse();

		try {

			List<TeamEntity> teamEntityList = teamRepository.fetchByBusinessUnitId(teamRequest.getBusinessUnitId());

			for (TeamEntity team_entity : teamEntityList) {

				if (!handleTeamUpdate(team_entity, teamRequest)) {

					setDuplicateTeamResponse(teamResponse);

					return teamResponse;
				}
			}

			TeamRequest teamRequestEvent = new TeamRequest();
			mapper.map(teamRequest, teamRequestEvent);
			mapper.map(teamRequest, teamEntity);
			teamEntity = teamRepository.save(teamEntity);
			teamRequest.setTeamId(teamEntity.getTeamId());
			teamResponse.setStatus(TenantManagerConstants.SUCCESS);
			teamResponse.setTeamRequest(teamRequest);
			eventPublisher.teamSaveUpdateEvent(teamRequestEvent, teamRequest, traceId);

		} catch (Exception e) {

			log.error("Exception in createTeam() -> ", e);
			ErrorResponse errResponse = new ErrorResponse();
			errResponse.setErrorCode(e.getMessage());
			teamResponse.setErrorResponse(errResponse);
			teamResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return teamResponse;
	}

	private boolean handleTeamUpdate(TeamEntity teamEntity, TeamRequest teamRequest) {

		boolean isSaveTeam = true;
		// TODO: figure out why these logs are here and remove them if possible

		// condition team save/update without changing the team name
		if (teamEntity.getTeamId().equals(teamRequest.getTeamId()) && teamEntity.getBusinessUnitId()
				.equals(teamRequest.getBusinessUnitId()) && (teamRequest.getTeamName().replace(" ", "")
				.equalsIgnoreCase(teamEntity.getTeamName().replace(" ", "")))) {

			log.info("inside block 1");

		} else if (!(teamEntity.getTeamId().equals(teamRequest.getTeamId())) && teamEntity.getBusinessUnitId()
				.equals(teamRequest.getBusinessUnitId()) && (teamRequest.getTeamName().replace(" ", "")
				.equalsIgnoreCase(teamEntity.getTeamName().replace(" ", "")))) {

			// duplicate team
			isSaveTeam = false;
			log.info("inside block 2");

		} else if (teamRequest.getTeamId() == null && teamEntity.getBusinessUnitId()
				.equals(teamRequest.getBusinessUnitId()) && (teamRequest.getTeamName().replace(" ", "")
				.equalsIgnoreCase(teamEntity.getTeamName().replace(" ", "")))) {

			isSaveTeam = false;
			log.info("inside block  3");
		}

		return isSaveTeam;
	}

	private void setDuplicateTeamResponse(TeamResponse teamResponse) {

		teamResponse.setStatus(TenantManagerConstants.FAIL);
		ErrorResponse errResponse = new ErrorResponse();
		errResponse.setErrorCode(TenantManagerConstants.TEAM_RECORD_EXISTED);
		teamResponse.setErrorResponse(errResponse);
	}

	@Override
	public TeamResponse getTeamByBusinessUnit(Long businessUnitId) {

		TeamResponse teamResponse = new TeamResponse();

		try {

			List<TeamEntity> activeTeams = new LinkedList<>();
			List<TeamEntity> inactiveTeams = new LinkedList<>();
			List<TeamEntity> futureTeams = new LinkedList<>();
			List<TeamEntity> teamEntity = new LinkedList<>();
			List<TeamEntity> teamEntityList1 = teamRepository.fetchByBusinessUnitId(businessUnitId);
			List<TeamVO> teamVOList = new ArrayList<>();
			List<TeamEntity> teamEntityList = new ArrayList<>();

			if (teamEntityList1 != null && !teamEntityList1.isEmpty()) {

				for (TeamEntity team_entity : teamEntityList1) {

					TeamEntity teamEnt = new TeamEntity();
					mapper.map(team_entity, teamEnt);

					if (TenantManagerConstants.BUSINESS_UNIT_STATUS_ACTIVE.equals(
							getBusinessUnitStatus(team_entity.getEffectiveStartDate(),
									team_entity.getEffectiveEndDate()))) {

						teamEnt.setTeamStatus(TenantManagerConstants.BUSINESS_UNIT_STATUS_ACTIVE);
						activeTeams.add(teamEnt);

					} else if (TenantManagerConstants.BUSINESS_UNIT_STATUS_FUTURE.equals(
							getBusinessUnitStatus(team_entity.getEffectiveStartDate(),
									team_entity.getEffectiveEndDate()))) {

						teamEnt.setTeamStatus(TenantManagerConstants.BUSINESS_UNIT_STATUS_FUTURE);
						futureTeams.add(teamEnt);

					} else if (TenantManagerConstants.BUSINESS_UNIT_STATUS_INACTIVE.equals(
							getBusinessUnitStatus(team_entity.getEffectiveStartDate(),
									team_entity.getEffectiveEndDate()))) {

						teamEnt.setTeamStatus(TenantManagerConstants.BUSINESS_UNIT_STATUS_INACTIVE);
						inactiveTeams.add(teamEnt);
					}
				}

				addTeam(teamEntity, inactiveTeams, activeTeams, futureTeams);
				teamEntityList.addAll(teamEntity);
			}

			mapper.map(teamEntityList, teamVOList, true);
			teamResponse.setStatus(TenantManagerConstants.SUCCESS);

		} catch (Exception e) {

			log.error("Exception in getTeamByBusinessUnit() -> ", e);
			ErrorResponse errResponse = new ErrorResponse();
			errResponse.setErrorCode(e.getMessage());
			teamResponse.setErrorResponse(errResponse);
			teamResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return teamResponse;
	}

	private void addTeam(List<TeamEntity> teamEntity, List<TeamEntity> inactiveTeams, List<TeamEntity> activeTeams,
			List<TeamEntity> futureTeams) {

		if (!activeTeams.isEmpty()) {

			activeTeams.sort(Comparator.comparing(TeamEntity::getTeamName, String.CASE_INSENSITIVE_ORDER));
			teamEntity.addAll(activeTeams);
		}

		if (!futureTeams.isEmpty()) {

			futureTeams.sort(Comparator.comparing(TeamEntity::getTeamName, String.CASE_INSENSITIVE_ORDER));
			teamEntity.addAll(futureTeams);
		}

		if (!inactiveTeams.isEmpty()) {

			inactiveTeams.sort(Comparator.comparing(TeamEntity::getTeamName, String.CASE_INSENSITIVE_ORDER));
			teamEntity.addAll(inactiveTeams);
		}

	}

	public String getBusinessUnitStatus(LocalDate effectiveStartDate, LocalDate effectiveEndDate) {

		String businessUnitStatus;
		LocalDate currentDate = DateTimeProvider.get().timeNow().toLocalDate();

		if ((effectiveStartDate.isBefore(currentDate) || effectiveStartDate.equals(currentDate)) && (
				effectiveEndDate == null || effectiveEndDate.isAfter(currentDate) || effectiveEndDate.equals(
						currentDate))) {

			businessUnitStatus = TenantManagerConstants.BUSINESS_UNIT_STATUS_ACTIVE;

		} else if (effectiveStartDate.isAfter(currentDate) && (effectiveEndDate == null || effectiveEndDate.isAfter(
				effectiveStartDate) || effectiveEndDate.equals(effectiveStartDate))) {

			businessUnitStatus = TenantManagerConstants.BUSINESS_UNIT_STATUS_FUTURE;

		} else {

			businessUnitStatus = TenantManagerConstants.BUSINESS_UNIT_STATUS_INACTIVE;
		}

		return businessUnitStatus;
	}

	public String getTeamUserStatus(LocalDate effectiveStartDate, LocalDate effectiveEndDate) {

		String businessUnitStatus;
		LocalDate currentDate = DateTimeProvider.get().timeNow().withZoneSameInstant(ZoneOffset.UTC).toLocalDate();

		if (effectiveStartDate.isBefore(currentDate.plusDays(1L)) && (effectiveEndDate == null
				|| effectiveEndDate.isAfter(currentDate))) {

			businessUnitStatus = TenantManagerConstants.BUSINESS_UNIT_STATUS_ACTIVE;

		} else if (effectiveStartDate.isAfter(currentDate) && (effectiveEndDate == null || effectiveEndDate.isAfter(
				effectiveStartDate))) {

			businessUnitStatus = TenantManagerConstants.BUSINESS_UNIT_STATUS_FUTURE;

		} else {

			businessUnitStatus = TenantManagerConstants.BUSINESS_UNIT_STATUS_INACTIVE;
		}

		return businessUnitStatus;
	}

	@Override
	public TeamResponse getTeamsByProjectAndBusinessUnit(Long projectId, Long businessUnitId) {

		TeamResponse teamResponse = new TeamResponse();

		try {

			List<TeamCombinedVO> activeTeams = new LinkedList<>();
			List<TeamCombinedVO> inactiveTeams = new LinkedList<>();
			List<TeamCombinedVO> futureTeams = new LinkedList<>();
			List<TeamCombinedVO> teamList = new ArrayList<>();
			List<TeamCombinedVO> teamCombinedListFromDB;

			if (businessUnitId == null) {

				teamCombinedListFromDB = businessUnitRepository.fetchByProjectId(projectId);

			} else {

				teamCombinedListFromDB = businessUnitRepository.fetchByBusinessUnitAndProjectId(projectId,
						businessUnitId);
			}

			for (TeamCombinedVO team : teamCombinedListFromDB) {

				if (team.getTeamId() != null && team.getProjectId() != null) {

					List<UserStaffCombinedVO> users = getUsersAndStaffByTeam(team.getTeamId(), team.getProjectId());
					team.setUsers(users);
				}

				if (team.getEffectiveStartDate() != null && (TenantManagerConstants.BUSINESS_UNIT_STATUS_ACTIVE.equals(
						getBusinessUnitStatus(team.getEffectiveStartDate(), team.getEffectiveEndDate())))) {

					team.setTeamStatus(TenantManagerConstants.BUSINESS_UNIT_STATUS_ACTIVE);
					activeTeams.add(team);

				} else if (team.getEffectiveStartDate() != null
						&& (TenantManagerConstants.BUSINESS_UNIT_STATUS_FUTURE.equals(
						getBusinessUnitStatus(team.getEffectiveStartDate(), team.getEffectiveEndDate())))) {

					team.setTeamStatus(TenantManagerConstants.BUSINESS_UNIT_STATUS_FUTURE);
					futureTeams.add(team);

				} else if (team.getEffectiveStartDate() != null
						&& (TenantManagerConstants.BUSINESS_UNIT_STATUS_INACTIVE.equals(
						getBusinessUnitStatus(team.getEffectiveStartDate(), team.getEffectiveEndDate())))) {

					team.setTeamStatus(TenantManagerConstants.BUSINESS_UNIT_STATUS_INACTIVE);
					inactiveTeams.add(team);
				}
			}

			addTeamVO(teamList, inactiveTeams, activeTeams, futureTeams);
			teamResponse.setTeamList(teamList);
			teamResponse.setStatus(TenantManagerConstants.SUCCESS);

		} catch (Exception e) {

			log.error("Exception in getTeamsByProjectAndBusinessUnit() -> ", e);
			ErrorResponse errResponse = new ErrorResponse();
			errResponse.setErrorCode(e.getMessage());
			teamResponse.setErrorResponse(errResponse);
			teamResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return teamResponse;
	}

	private void addTeamVO(List<TeamCombinedVO> teamList, List<TeamCombinedVO> inactiveTeams,
			List<TeamCombinedVO> activeTeams, List<TeamCombinedVO> futureTeams) {

		if (!activeTeams.isEmpty()) {

			activeTeams.sort(Comparator.comparing(TeamCombinedVO::getTeamName, String.CASE_INSENSITIVE_ORDER));
			teamList.addAll(activeTeams);
		}

		if (!futureTeams.isEmpty()) {

			futureTeams.sort(Comparator.comparing(TeamCombinedVO::getTeamName, String.CASE_INSENSITIVE_ORDER));
			teamList.addAll(futureTeams);
		}

		if (!inactiveTeams.isEmpty()) {

			inactiveTeams.sort(Comparator.comparing(TeamCombinedVO::getTeamName, String.CASE_INSENSITIVE_ORDER));
			teamList.addAll(inactiveTeams);
		}

	}

	private List<UserStaffCombinedVO> getUsersAndStaffByTeam(Long teamId, Long projectId) {

		List<UserStaffCombinedVO> userStaffList = new ArrayList<>();
		UserStaffCombinedVO supervisorUser = null;

		try {

			List<TeamUserEntity> teamUserEntities = teamUserRepository.fetchByTeamId(teamId);
			log.info("teamUserEntities {} ", teamUserEntities.size());

			for (TeamUserEntity teamUserEntity : teamUserEntities) {

				String status = setStatusFromDates(teamUserEntity);

				if (status != null && !(TenantManagerConstants.BUSINESS_UNIT_STATUS_INACTIVE.equals(status))) {

					UserStaffCombinedVO userStaffCombinedVO = userRepository.fetchUserAndStaffByIds(
							teamUserEntity.getUserId(), projectId);

					if (userStaffCombinedVO != null) {

						userStaffCombinedVO.setSupervisorFlag(teamUserEntity.isSupervisorFlag());
						TeamUserVO teamUserVO = new TeamUserVO();
						mapper.map(teamUserEntity, teamUserVO, true);
						userStaffCombinedVO.setTeamUSer(teamUserVO);

						if (teamUserEntity.isSupervisorFlag()) {

							supervisorUser = userStaffCombinedVO;

						} else {

							userStaffList.add(userStaffCombinedVO);
						}

						log.info("inside add user list {} ", teamUserVO.getTeamUserId());
					}
				}
			}

			userStaffList.sort((u1, u2) -> u1.getFirstName().compareToIgnoreCase(u2.getFirstName()));

			if (supervisorUser != null) {

				userStaffList.addFirst(supervisorUser);
			}

		} catch (Exception ex) {

			log.error("Exception in getUsersAndStaffByTeam() -> ", ex);
		}

		return userStaffList;
	}

	@Override
	public TeamsIdNamesResponse getTeamIdsByUserId(Long userId) {

		TeamsIdNamesResponse response = new TeamsIdNamesResponse();
		List<TeamsIdNamesInfo> userData = new ArrayList<>();
		List<TeamRequest> teamData = teamUserRepository.getTeamIdAndNames(userId);

		if (teamData != null && !teamData.isEmpty()) {

			teamData.forEach(team -> {

				TeamsIdNamesInfo teamIdNames = new TeamsIdNamesInfo();
				teamIdNames.setTeamId(team.getTeamId());
				teamIdNames.setTeamName(team.getTeamName());
				userData.add(teamIdNames);
			});
		}

		response.setData(userData);
		response.setStatus(TenantManagerConstants.SUCCESS);

		return response;
	}

	private String setStatusFromDates(TeamUserEntity teamUserEntity) {

		String status = null;

		if (teamUserEntity.getEffectiveStartDate() != null) {

			status = getTeamUserStatus(teamUserEntity.getEffectiveStartDate(), teamUserEntity.getEffectiveEndDate());
			log.info("Team user status {} ", status);
		}

		return status;
	}

}
