package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.ProjectEntity;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.lang.NonNull;

import java.io.Serial;
import java.util.ArrayList;
import java.util.List;

public class ProjectSpecification implements Specification<ProjectEntity> {

	@Serial
	private static final long serialVersionUID = 5310253956340151538L;

	private final ProjectEntity projectEntity;

	public ProjectSpecification(ProjectEntity projectEntity) {

		this.projectEntity = projectEntity;
	}

	private Predicate andTogether(List<Predicate> predicates, CriteriaBuilder cb) {

		return cb.and(predicates.toArray(new Predicate[0]));
	}

	@Override
	public Predicate toPredicate(@NonNull Root<ProjectEntity> root, CriteriaQuery<?> query,
			@NonNull CriteriaBuilder cb) {

		List<Predicate> predicates = new ArrayList<>();

		if (!StringUtils.isBlank(projectEntity.getState())) {

			predicates.add(cb.like(cb.lower(root.get("state")), projectEntity.getState() + "%"));
		}

		if (!StringUtils.isBlank(projectEntity.getCountry())) {

			predicates.add(cb.like(cb.lower(root.get("country")), projectEntity.getCountry() + "%"));
		}

		if (!StringUtils.isBlank(projectEntity.getStateAgencyName())) {

			predicates.add(cb.like(cb.lower(root.get("stateAgencyName")), projectEntity.getStateAgencyName() + "%"));
		}

		if (!StringUtils.isBlank(projectEntity.getProjectName())) {

			predicates.add(cb.like(cb.lower(root.get("projectName")), projectEntity.getProjectName() + "%"));
		}

		if (!StringUtils.isBlank(projectEntity.getProgramName())) {

			predicates.add(cb.like(cb.lower(root.get("programName")), projectEntity.getProgramName() + "%"));
		}

		if (!StringUtils.isBlank(projectEntity.getCorrelationId())) {

			predicates.add(cb.like(cb.lower(root.get("correlationId")), projectEntity.getCorrelationId()));
		}

		return andTogether(predicates, cb);
	}

}
