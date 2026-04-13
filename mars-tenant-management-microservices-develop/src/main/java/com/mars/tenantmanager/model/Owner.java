package com.mars.tenantmanager.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * Represents the owner of an Amazon S3 bucket.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Owner implements Serializable {

	@Serial
	private static final long serialVersionUID = -8916731456944569115L;

	private String displayName;

	private String id;

}
