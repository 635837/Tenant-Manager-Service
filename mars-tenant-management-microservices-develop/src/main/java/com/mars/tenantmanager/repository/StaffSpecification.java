package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.StaffEntity;
import com.mars.tenantmanager.model.UserEntity;
import com.mars.tenantmanager.util.TenantManagerConstants;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.lang.NonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
public class StaffSpecification implements Specification<StaffEntity> {

	private final StaffEntity staffEntity;

	public StaffSpecification(StaffEntity staffEntity) {

		this.staffEntity = staffEntity;
	}

	private Predicate andTogether(List<Predicate> predicates, CriteriaBuilder cb) {

		return cb.and(predicates.toArray(new Predicate[0]));
	}

	@Override
	public Predicate toPredicate(@NonNull Root<StaffEntity> root, CriteriaQuery<?> query, @NonNull CriteriaBuilder cb) {

		List<Predicate> predicates = new ArrayList<>();

		if (!StringUtils.isBlank(staffEntity.getFirstName())) {

			predicates.add(cb.like(cb.lower(root.get(TenantManagerConstants.USER_FIRSTNAME)),
					staffEntity.getFirstName() + "%"));
		}

		if (!StringUtils.isBlank(staffEntity.getLastName())) {

			predicates.add(
					cb.like(cb.lower(root.get(TenantManagerConstants.USER_LASTNAME)), staffEntity.getLastName() + "%"));
		}

		if (!StringUtils.isBlank(staffEntity.getMaxId())) {

			predicates.add(
					cb.like(cb.lower(root.get(TenantManagerConstants.USER_MAX_ID)), staffEntity.getMaxId() + "%"));
		}

		if (!StringUtils.isBlank(staffEntity.getEmail())) {

			predicates.add(
					cb.like(cb.lower(root.get(TenantManagerConstants.USER_EMAIL)), staffEntity.getEmail() + "%"));
		}

		toPredicateExt(predicates, cb, root);

		return andTogether(predicates, cb);
	}

	private void toPredicateExt(List<Predicate> predicates, CriteriaBuilder cb, Root<StaffEntity> root) {

		if (staffEntity != null) {

			List<UserEntity> userEntities = Optional.ofNullable(staffEntity.getUsersList())
					.orElse(Collections.emptyList());
			Join<StaffEntity, UserEntity> groupJoin = root.join(TenantManagerConstants.USERS);

			for (UserEntity u : userEntities) {

				setPredicates(predicates, u, groupJoin, cb);
			}
		}
	}

	private void setPredicates(List<Predicate> predicates, UserEntity u, Join<StaffEntity, UserEntity> groupJoin,
			CriteriaBuilder cb) {

		if (u.getProjectId() != null) {

			predicates.add(cb.equal(groupJoin.<Long>get(TenantManagerConstants.PROJECT_ID), u.getProjectId()));
		}

		log.info("userStatus {}", u.getUserStatus());

		if (!StringUtils.isBlank(u.getUserStatus())) {

			predicates.add(cb.equal(cb.lower(groupJoin.get(TenantManagerConstants.USER_STATUS)), u.getUserStatus()));
		}

		log.info("predicates {}", predicates);

		if (!StringUtils.isBlank(u.getAccountType())) {

			predicates.add(cb.like(cb.lower(groupJoin.get(TenantManagerConstants.USER_ACCOUNT_TYPE)),
					u.getAccountType() + "%"));
		}

		if (!StringUtils.isBlank(u.getApplicationType())) {

			predicates.add(
					cb.equal(cb.lower(groupJoin.get(TenantManagerConstants.APPLICATION_TYPE)), u.getApplicationType()));
		}
	}

}
