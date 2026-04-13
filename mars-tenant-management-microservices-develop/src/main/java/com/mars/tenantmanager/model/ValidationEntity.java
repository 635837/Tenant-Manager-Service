package com.mars.tenantmanager.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.Generated;

import java.io.Serial;
import java.io.Serializable;

@Data
@Entity
@Table(name = "FIELD_VALIDATION")
@Generated
public class ValidationEntity implements Serializable {

	@Serial
	private static final long serialVersionUID = -961340595323384700L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "FIELD_VALIDATION_ID")
	private Long fieldValidationId;

	@Column(name = "REQUIRED")
	private boolean required;

	@Column(name = "MINLENGTH")
	private Long minLength;

	@Column(name = "MINLENGTHTEXT")
	private String minLengthText;

	@Column(name = "MAXLENGTH")
	private Long maxLength;

	@Column(name = "MAXLENGTHTEXT")
	private String maxLengthText;

	@Column(name = "STRING")
	private boolean string;

	@Column(name = "NUMBER")
	private boolean number;

	@Column(name = "EMAIL")
	private boolean email;

	@Column(name = "EMAILTEXT")
	private String emailText;

	@Column(name = "PHONENUMBER")
	private boolean phonenumber;

	@Column(name = "PHONENUMBERTEXT")
	private String phonenumberText;

	@Column(name = "ERRORTEXT")
	private String errorText;

}
