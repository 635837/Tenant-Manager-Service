package com.mars.tenantmanager.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.mars.tenantmanager.model.MicroServiceEndpointEntity;

@Repository
public interface MicroserviceEndpointRepository extends JpaRepository<MicroServiceEndpointEntity, Long>,
		JpaSpecificationExecutor<MicroServiceEndpointEntity> {

	Optional<MicroServiceEndpointEntity> findByEndpointAndEndpointTypeAndMicroserviceName(String endpoint, String endpointType,
																						 String microserviceName);

	@Query(value = "SELECT * FROM MICROSERVICE_ENDPOINT t order by MICROSERVICE_NAME", nativeQuery = true)
	List<MicroServiceEndpointEntity> getAllEndpoints();

	@Query(value = "SELECT * FROM MICROSERVICE_ENDPOINT t WHERE t.MICROSERVICE_NAME = ?1 order by MICROSERVICE_NAME", nativeQuery = true)
	List<MicroServiceEndpointEntity> getEndpointsByMicroService(String microServiceName);

}
