package com.mars.tenantmanager.util;

import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import com.nimbusds.jose.shaded.gson.JsonElement;
import com.nimbusds.jose.shaded.gson.JsonPrimitive;
import com.nimbusds.jose.shaded.gson.JsonSerializationContext;
import com.nimbusds.jose.shaded.gson.JsonSerializer;


public class LocalDateGsonAdapter implements JsonSerializer<LocalDate> {

	@Override
	public JsonElement serialize(LocalDate src, Type typeOfSrc, JsonSerializationContext context) {

		return new JsonPrimitive(src.format(DateTimeFormatter.ISO_LOCAL_DATE));
	}

}
