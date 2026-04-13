package com.mars.tenantmanager.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Date;

@Getter
@Setter
public class S3ObjectSummary implements Serializable {

	/** The name of the bucket in which this object is stored */
	protected String bucketName;

	/** The key under which this object is stored */
	protected String key;

	/** Hex encoded MD5 hash of this object's contents, as computed by Amazon S3 */
	protected String eTag;

	/** The size of this object, in bytes */
	protected long size;

	/** The date, according to Amazon S3, when this object was last modified */
	protected Date lastModified;

	/** The class of storage used by Amazon S3 to store this object */
	protected String storageClass;

	/**
	 * The owner of this object - can be null if the requester doesn't have permission to view object ownership
	 * information
	 */
	protected Owner owner;

	/**
	 * The restore status of this object - can be null if the requester doesn't provide OptionalObjectAttribute header
	 * in the request
	 */
	protected RestoreStatus restoreStatus;

	@Override
	public String toString() {

		return "S3ObjectSummary{" + "bucketName='" + bucketName + '\'' + ", key='" + key + '\'' + ", eTag='" + eTag
				+ '\'' + ", size=" + size + ", lastModified=" + lastModified + ", storageClass='" + storageClass + '\''
				+ ", owner=" + owner + '\'' + ", restoreStatus=" + restoreStatus + '}';
	}

}
