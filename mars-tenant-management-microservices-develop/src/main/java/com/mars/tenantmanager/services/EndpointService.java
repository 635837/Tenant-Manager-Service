package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.ErrorLogVO;
import com.mars.tenantmanager.contract.MicroServiceEndpointVO;
import com.mars.tenantmanager.model.MicroServiceEndpointEntity;
import com.mars.tenantmanager.model.v2.ApigeeErrorLog;
import com.mars.tenantmanager.repository.MicroserviceEndpointRepository;
import com.mars.tenantmanager.repository.v2.ApigeeErrorLogRepository;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.maximus.mars.contract.BaseResponse;
import com.maximus.mars.contract.ValidationError;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.mars.tenantmanager.util.TenantManagerConstants.FAIL;
import static com.mars.tenantmanager.util.TenantManagerConstants.SUCCESS;

@Service
@Slf4j
@RequiredArgsConstructor
public class EndpointService {

	private final MicroserviceEndpointRepository endpointRepository;

	private final ApigeeErrorLogRepository apigeeErrorLogRepository;

	private final TMDozerMapper mapper;

	@Transactional
	public BaseResponse saveEndpoints(List<MicroServiceEndpointVO> endpointVOS) {

		BaseResponse response = new BaseResponse();

		if (CollectionUtils.isNotEmpty(endpointVOS)) {

			endpointVOS.forEach(endpointVO -> saveEndpoint(endpointVO, response));
			response.setStatus(SUCCESS);

			if (CollectionUtils.isNotEmpty(response.getValidationList())) {

				response.setStatus(FAIL);
			}
		}

		return response;
	}

	@Transactional
	public List<MicroServiceEndpointVO> getAllEndpoints() {

		List<MicroServiceEndpointEntity> endpointEntities = endpointRepository.getAllEndpoints();

		return getMicroServiceEndpointVOS(endpointEntities);
	}

	@Transactional
	public List<MicroServiceEndpointVO> getEndpointsByMicroService(String microServiceName) {

		List<MicroServiceEndpointEntity> endpointEntities = endpointRepository.getEndpointsByMicroService(
				microServiceName);

		return getMicroServiceEndpointVOS(endpointEntities);
	}

	private void saveEndpoint(MicroServiceEndpointVO endpointVO, BaseResponse response) {

		MicroServiceEndpointEntity endpointEntity = null;
		boolean validEndpoint = true;

		if (Objects.nonNull(endpointVO.getEndpointId())) {

			Optional<MicroServiceEndpointEntity> entity = endpointRepository.findById(endpointVO.getEndpointId());

			if (entity.isPresent()) {

				endpointEntity = entity.get();

			} else {

				validEndpoint = false;
				createErrorResponse(endpointVO, response,
						"Could not find endpoint for endpointId : " + endpointVO.getEndpointId());
			}

		} else {

			endpointEntity = endpointRepository.findByEndpointAndEndpointTypeAndMicroserviceName(
					endpointVO.getEndpoint(), endpointVO.getEndpointType(), endpointVO.getMicroserviceName()).orElse(null);
		}

		if (validEndpoint) {

			if (Objects.isNull(endpointEntity)) {

				endpointEntity = new MicroServiceEndpointEntity();
				mapper.map(endpointVO, endpointEntity);

			} else {

				endpointEntity.setEndpoint(endpointVO.getEndpoint());
				endpointEntity.setDescription(endpointVO.getDescription());
			}

			endpointEntity.setEndpointType(endpointVO.getEndpointType().toUpperCase());

			endpointRepository.save(endpointEntity);
		}
	}

	private void createErrorResponse(MicroServiceEndpointVO endpointVO, BaseResponse response, String errorMessage) {

		log.error("Error processing endpoint request with {}", endpointVO);
		ValidationError validationError = new ValidationError();
		validationError.setValidationErrorCode(errorMessage);

		if (Objects.isNull(response.getValidationList())) {

			response.setValidationList(List.of(validationError));

		} else {

			response.getValidationList().add(validationError);
		}
	}

	private List<MicroServiceEndpointVO> getMicroServiceEndpointVOS(List<MicroServiceEndpointEntity> endpointEntities) {

		List<MicroServiceEndpointVO> endpointVOS = new ArrayList<>();

		if (CollectionUtils.isNotEmpty(endpointEntities)) {

			endpointEntities.forEach(e -> {

				MicroServiceEndpointVO endpointVO = new MicroServiceEndpointVO();
				mapper.map(e, endpointVO, true);
				endpointVOS.add(endpointVO);
			});
		}

		return endpointVOS;
	}

	public BaseResponse saveErrorLog(ErrorLogVO errorLogVO) {

		log.error("Failed to retrieve apigee cache {}", errorLogVO);
		BaseResponse baseResponse = new BaseResponse();
		ApigeeErrorLog apigeeErrorLog = new ApigeeErrorLog();
		mapper.map(errorLogVO, apigeeErrorLog);
		apigeeErrorLog = apigeeErrorLogRepository.save(apigeeErrorLog);
		baseResponse.setStatus(SUCCESS);
		log.error("Failed to retrieve apigee cache {}", apigeeErrorLog);

		return baseResponse;
	}

}
