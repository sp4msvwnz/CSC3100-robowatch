package com.robowatch.mqtt;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Objects;

/** 
 * Represetation of temperature MQTT message with the timestamp
 *
 * Proposed formating for Story #9
 * @Author: Diego Martinez Parra
 * @Version: 1.0
 */

public record TemperatureMqttPayload(double value, Instant timestamp) {

	public TemperatureMqttPayload {
        	if (!Double.isFinite(value)) {
			throw new IllegalArgumentException("Temperature must be finite");
        	}

        	Objects.requireNonNull(timestamp, "timestamp");
	}

	public static TemperatureMqttPayload parse(String payload) {

        	if (payload == null || payload.isBlank()) {
            	throw new IllegalArgumentException("Temperature payload cannot be empty");
      	 	}

        	final JsonElement parsed;

        	try {
            	parsed = JsonParser.parseString(payload);
        	} catch (JsonParseException error) {
            	throw new IllegalArgumentException("Invalid JSON payload", error);
        	}

        	if (!parsed.isJsonObject()) {
            	throw new IllegalArgumentException("Payload must be a JSON object");
        	}

        	JsonObject object = parsed.getAsJsonObject();

        	JsonElement value = object.get("value");
        	JsonElement timestamp = object.get("timestamp");

        	if (object.size() != 2 || value == null || !value.isJsonPrimitive()
                	|| !value.getAsJsonPrimitive().isNumber()) {
            	throw new IllegalArgumentException("Invalid temperature value or message structure");
        	}

        	double temperature = value.getAsDouble();

        	if (!Double.isFinite(temperature)) {
            	throw new IllegalArgumentException("Temperature must be finite");
        	}

        	if (timestamp == null || !timestamp.isJsonPrimitive()
                	|| !timestamp.getAsJsonPrimitive().isString()) {
            	throw new IllegalArgumentException("Invalid timestamp");
        	}

        	try {
            	Instant time = Instant.parse(timestamp.getAsString());

            	return new TemperatureMqttPayload(temperature, time);

        	} catch (DateTimeParseException error) {
            	throw new IllegalArgumentException("Invalid timestamp format", error);
        	}
    	}


	/** 
	 * @param and @return JSON containing temperature and  Timestamp
	 */

	public String toJson() {
		JsonObject object = new JsonObject();

		object.addProperty("value", value);
		object.addProperty("timestamp", timestamp.toString());

		return object.toString();
	}
}
