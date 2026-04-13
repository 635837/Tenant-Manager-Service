package com.mars.tenantmanager.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;

import java.util.Arrays;

@Slf4j
public class Base64Util {

	private Base64Util() {

		throw new IllegalStateException("Utility class");
	}

	public static String getBase64Encode(String input) {

		byte[] byteArray = Base64.decodeBase64(input.getBytes());

		// Print the decoded array
		log.info("printing decoded byteArray {}", Arrays.toString(byteArray));

		// Print the decoded string
		return new String(byteArray);
	}

	public static String getBase64Decode(String input) {

		byte[] encodedBytes = Base64.encodeBase64(input.getBytes());

		return new String(encodedBytes);
	}

}
