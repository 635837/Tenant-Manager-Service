package com.mars.tenantmanager.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

import com.maximus.mars.crm.multitenant.model.Auditable;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "PROJECT_ROLE")
public class ProjectRoleEntity extends Auditable implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PROJECT_ROLE_ID")
	private Long projectRoleId;

	@Column(name = "PROJECT_ID")
	private Long projectId;

	@Column(name = "ROLE_NAME")
	private String roleName;

	@Column(name = "ACTIVE_IND")
	private Boolean activeInd;

	@Column(name = "ROLE_DESC")
	private String roleDesc;

	@Column(name = "ROLE_STATUS")
	private String roleStatus;

	@Column(name = "START_DATE")
	private LocalDate startDate;

	@Column(name = "END_DATE")
	private LocalDate endDate;

	@Column(name = "GENERIC_FIELD1_TXT")
	public String genericFieldText1;

	@Column(name = "GENERIC_FIELD2_TXT")
	public String genericFieldText2;

	@Column(name = "GENERIC_FIELD3_TXT")
	public String genericFieldText3;

	@Column(name = "GENERIC_FIELD4_TXT")
	public String genericFieldText4;

	@Column(name = "GENERIC_FIELD1_NUM")
	public Long genericFieldNumber1;

	@Column(name = "GENERIC_FIELD2_NUM")
	public Long genericFieldNumber2;

	@Column(name = "GENERIC_FIELD3_NUM")
	public Long genericFieldNumber3;

	@Column(name = "GENERIC_FIELD4_NUM")
	public Long genericFieldNumber4;

	@Column(name = "GENERIC_FIELD1_DATE")
	public ZonedDateTime genericFieldDate1;

	@Column(name = "GENERIC_FIELD2_DATE")
	public ZonedDateTime genericFieldDate2;

	@Column(name = "GENERIC_FIELD3_DATE")
	public ZonedDateTime genericFieldDate3;

	@Column(name = "GENERIC_FIELD4_DATE")
	public ZonedDateTime genericFieldDate4;

	@Column(name = "CORRELATION_ID")
	private String correlationId;

	@Column(name = "UIID")
	private String uiid;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn(name = "PROJECT_ROLE_ID", insertable = false, nullable = false)
	private List<UserProjectRoleEntity> userProjectRoles;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn(name = "PROJECT_ROLE_ID", insertable = false, nullable = false)
	private List<ProjectRolePermissionEntity> projectRolePermission;

	@Override
	public String toString() {

		return "ProjectRoleEntity [projectRoleId=" + projectRoleId + ", projectId=" + projectId + ", roleName="
		        + roleName + ", activeInd=" + activeInd + ", roleDesc=" + roleDesc + ", roleStatus=" + roleStatus
		        + ", startDate=" + startDate + ", endDate=" + endDate + ", createdOn=" + getCreatedOn() + ", createdBy="
		        + getCreatedBy() + ", updatedOn=" + getUpdatedOn() + ", updatedBy=" + getUpdatedBy()
		        + ", genericFieldText1=" + genericFieldText1 + ", genericFieldText2=" + genericFieldText2
		        + ", genericFieldText3=" + genericFieldText3 + ", genericFieldText4=" + genericFieldText4
		        + ", genericFieldNumber1=" + genericFieldNumber1 + ", genericFieldNumber2=" + genericFieldNumber2
		        + ", genericFieldNumber3=" + genericFieldNumber3 + ", genericFieldNumber4=" + genericFieldNumber4
		        + ", genericFieldDate1=" + genericFieldDate1 + ", genericFieldDate2=" + genericFieldDate2
		        + ", genericFieldDate3=" + genericFieldDate3 + ", genericFieldDate4=" + genericFieldDate4
		        + ", correlationId=" + correlationId + ", uiid=" + uiid + ", userProjectRoles=" + userProjectRoles
		        + ", projectRolePermission=" + projectRolePermission + "]";
	}

}
