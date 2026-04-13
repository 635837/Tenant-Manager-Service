package com.mars.tenantmanager.model;

import lombok.Data;

import java.io.Serializable;
import java.time.Instant;

/**
 * <p>
 * Specifies the restoration status of an object. Objects in certain storage classes must be restored before they can be
 * retrieved. For more information about these storage classes and how to work with archived objects, see <a
 * href="https://docs.aws.amazon.com/AmazonS3/latest/userguide/archived-objects.html"> Working with archived objects</a>
 * in the <i>Amazon S3 User Guide</i>.
 * </p>
 */
@Data
public class RestoreStatus implements Serializable {

	/**
	 * Specifies whether the object is currently being restored or not
	 */
	private Boolean isRestoreInProgress;

	/**
	 * Indicates when the restored copy will expire. This value is only populated if the object has already been
	 * restored.
	 */
	private Instant restoreExpiryDate;

}
