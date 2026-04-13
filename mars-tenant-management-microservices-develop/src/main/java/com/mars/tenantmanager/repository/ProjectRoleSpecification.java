package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.ProjectRoleEntity;
import com.mars.tenantmanager.util.TenantManagerConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("serial")
@Slf4j
public class ProjectRoleSpecification implements Specification<ProjectRoleEntity> {

	private final ProjectRoleEntity roleEntity;
	private final String check;

	public ProjectRoleSpecification(ProjectRoleEntity roleEntity, String check) {

		this.roleEntity = roleEntity;
		this.check = check;
	}

	private Predicate andTogether(List<Predicate> predicates, CriteriaBuilder cb) {

		return cb.and(predicates.toArray(new Predicate[0]));
	}

	@Override
	public Predicate toPredicate(Root<ProjectRoleEntity> root, CriteriaQuery<?> query, CriteriaBuilder cb) {

		List<Predicate> predicates = new ArrayList<>();

		if (roleEntity.getRoleName() != null && !roleEntity.getRoleName().equals("")) {

			predicates
					.add(cb.like(cb.upper(root.get("roleName")), roleEntity.getRoleName().toLowerCase().toUpperCase()));
		}

		if (roleEntity.getRoleDesc() != null && !roleEntity.getRoleDesc().equals("")) {

			predicates.add(cb.like(cb.upper(root.get("roleDesc")),
					"%" + roleEntity.getRoleDesc().toLowerCase().toUpperCase() + "%"));
		}

		if (roleEntity.getRoleStatus() != null && !roleEntity.getRoleStatus().equals("")) {

			if (roleEntity.getRoleStatus().equals(TenantManagerConstants.ROLE_STATUS_ALL)) {

				log.info("role status " + roleEntity.getRoleStatus());

			} else if (roleEntity.getRoleStatus().equals(TenantManagerConstants.ROLE_STATUS_ACTIVE)) {

				predicates.add(cb.or(
						cb.equal(root.get(TenantManagerConstants.END_DATE).as(LocalDate.class),
								roleEntity.getEndDate()),
						cb.greaterThan(root.get(TenantManagerConstants.END_DATE).as(LocalDate.class),
								roleEntity.getEndDate()),
						cb.isNull(root.get(TenantManagerConstants.END_DATE).as(LocalDate.class))));

			} else if (roleEntity.getRoleStatus().equals(TenantManagerConstants.ROLE_STATUS_INACTIVE)) {

				predicates.add(cb.lessThan(root.get(TenantManagerConstants.END_DATE).as(LocalDate.class),
						roleEntity.getEndDate()));
			}
		}

		toPredicateExt(predicates, cb, root);

		predicates.add(cb.equal(root.get("projectId"), roleEntity.getProjectId()));

		return andTogether(predicates, cb);
	}

	private void toPredicateExt(List<Predicate> predicates, CriteriaBuilder cb, Root<ProjectRoleEntity> root) {

		if (roleEntity.getStartDate() != null && roleEntity.getEndDate() != null) {

			log.info(roleEntity.getStartDate() + "  " + roleEntity.getEndDate());

			if (check.equals("creationDate")) {

				predicates.add(cb.between(root.get("createdOn").as(LocalDate.class), roleEntity.getStartDate(),
						roleEntity.getEndDate()));
			}

			if (check.equals("modifiedDate")) {

				predicates.add(cb.between(root.get("updatedOn").as(LocalDate.class), roleEntity.getStartDate(),
						roleEntity.getEndDate()));
			}
		}
	}

}
