package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.MicroServiceEndpointVO;
import com.mars.tenantmanager.model.MicroServiceEndpointEntity;
import com.mars.tenantmanager.repository.MicroserviceEndpointRepository;
import com.mars.tenantmanager.repository.v2.ApigeeErrorLogRepository;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.maximus.mars.contract.BaseResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith({ MockitoExtension.class })
class EndpointServiceTest {

	@InjectMocks
	EndpointService endpointService;

	@Mock
	private MicroserviceEndpointRepository endpointRepository;

	@Mock
	@SuppressWarnings("unused")
	private ApigeeErrorLogRepository apigeeErrorLogRepository;

	@Spy
	@SuppressWarnings("unused")
	private TMDozerMapper mapper;

	@BeforeEach
	void init() {

		ReflectionTestUtils.setField(endpointService, "mapper", new TMDozerMapper());
	}

	@Test
	void testGetAllEndpoints() {

		Mockito.when(endpointRepository.getAllEndpoints()).thenReturn(getEndpoints());

		List<MicroServiceEndpointVO> endpointVOS = endpointService.getAllEndpoints();

		assertEquals(1, endpointVOS.size());
		assertEquals("testUser", endpointVOS.getFirst().getCreatedBy());
		assertEquals("test description", endpointVOS.getFirst().getDescription());
		assertEquals("test/test", endpointVOS.getFirst().getEndpoint());
		assertEquals("GET", endpointVOS.getFirst().getEndpointType());
		assertEquals(endpointVOS.getFirst().getEndpointId(), Long.valueOf(1L));
		assertEquals("tenant-manager", endpointVOS.getFirst().getMicroserviceName());
	}

	@Test
	void testGetEndpointsByMicroserviceName() {

		Mockito.when(endpointRepository.getEndpointsByMicroService("tenant-manager")).thenReturn(getEndpoints());

		List<MicroServiceEndpointVO> endpointVOS = endpointService.getEndpointsByMicroService("tenant-manager");

		assertEquals(1, endpointVOS.size());
		assertEquals("testUser", endpointVOS.getFirst().getCreatedBy());
		assertEquals("test description", endpointVOS.getFirst().getDescription());
		assertEquals("test/test", endpointVOS.getFirst().getEndpoint());
		assertEquals("GET", endpointVOS.getFirst().getEndpointType());
		assertEquals(endpointVOS.getFirst().getEndpointId(), Long.valueOf(1L));
		assertEquals("tenant-manager", endpointVOS.getFirst().getMicroserviceName());
	}

	@Test
	void testSaveEndpointSuccess() {

		Mockito.when(endpointRepository.findByEndpointAndEndpointTypeAndMicroserviceName("test/test", "GET",
				"tenant-manager")).thenReturn(Optional.empty());

		BaseResponse response = endpointService.saveEndpoints(List.of(getEndpointVO()));

		assertEquals("success", response.getStatus());
	}

	@Test
	void testSaveEndpointSuccess3() {

		Mockito.when(endpointRepository.findByEndpointAndEndpointTypeAndMicroserviceName("test/test", "GET",
				"tenant-manager")).thenReturn(Optional.of(getMicroServiceEndpointEntity()));

		BaseResponse response = endpointService.saveEndpoints(List.of(getEndpointVO()));

		assertEquals("success", response.getStatus());
	}

	@Test
	void testSaveEndpointFailure2() {

		Mockito.when(endpointRepository.findById(1L)).thenReturn(Optional.empty());
		MicroServiceEndpointVO endpointVO = getEndpointVO();
		endpointVO.setEndpointId(1L);

		BaseResponse response = endpointService.saveEndpoints(List.of(endpointVO));

		assertEquals("fail", response.getStatus());
		assertEquals("Could not find endpoint for endpointId : 1",
				response.getValidationList().getFirst().getValidationErrorCode());
	}

	@Test
	void testSaveEndpointSuccess2() {

		Mockito.when(endpointRepository.findById(1L)).thenReturn(Optional.of(getMicroServiceEndpointEntity()));
		MicroServiceEndpointVO endpointVO = getEndpointVO();
		endpointVO.setEndpointId(1L);

		BaseResponse response = endpointService.saveEndpoints(List.of(endpointVO));

		assertEquals("success", response.getStatus());
	}

	private List<MicroServiceEndpointEntity> getEndpoints() {

		List<MicroServiceEndpointEntity> endpointEntities = new ArrayList<>();
		endpointEntities.add(getMicroServiceEndpointEntity());

		return endpointEntities;
	}

	private MicroServiceEndpointEntity getMicroServiceEndpointEntity() {

		MicroServiceEndpointEntity endpointEntity = new MicroServiceEndpointEntity();

		endpointEntity.setEndpointType("GET");
		endpointEntity.setEndpoint("test/test");
		endpointEntity.setDescription("test description");
		endpointEntity.setCreatedOn(new Date());
		endpointEntity.setCreatedBy("testUser");
		endpointEntity.setEndpointId(1L);
		endpointEntity.setMicroserviceName("tenant-manager");

		return endpointEntity;
	}

	private MicroServiceEndpointVO getEndpointVO() {

		MicroServiceEndpointVO endpointVO = new MicroServiceEndpointVO();

		endpointVO.setEndpointType("GET");
		endpointVO.setEndpoint("test/test");
		endpointVO.setDescription("test description");
		endpointVO.setCreatedOn(ZonedDateTime.now(ZoneOffset.UTC));
		endpointVO.setCreatedBy("testUser");
		endpointVO.setMicroserviceName("tenant-manager");

		return endpointVO;
	}

}
