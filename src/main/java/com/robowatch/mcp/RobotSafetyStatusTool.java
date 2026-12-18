
package com.robowatch.mcp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.robowatch.arm.ArmState;
import com.robowatch.common.RobotStatus;
import com.robowatch.common.RobotStatusStore;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Story #16 - Tasks #50 and #51.
 * Exposes the latest valid robot information to MCP.
 * @author: Diego Martinez Parra
 * @version: 1.0
 *
 */
public final class RobotSafetyStatusTool {

	public static final String NAME = "getRobotSafetyStatus";

    	private final RobotStatusStore store;
    	private final Gson gson = new GsonBuilder().serializeNulls().create();

    	private final AtomicReference<ArmState> publishedArmState = new AtomicReference<>();

    	public RobotSafetyStatusTool(RobotStatusStore store) {
        	this.store = Objects.requireNonNull(store);
    	}

    	/**
     	* Stores an arm state received from the MQTT arm topic.
     	*/
    	public void updatePublishedArmState(ArmState state) {
        	publishedArmState.set(Objects.requireNonNull(state));
    	}

    	/**
     	* Returns a fresh snapshot each time the tool is called.
     	*/
    	public String getRobotSafetyStatus() {

        	RobotStatus snapshot = store.getStatus();

        	Double distance = snapshot.getDistance();
        	Double temperature = snapshot.getTemperature();

        	boolean hasData = distance != null || temperature != null;

        	Map<String, Object> response = new LinkedHashMap<>();

        	response.put("status", hasData ? "DATA_AVAILABLE" : "NO_SENSOR_DATA");

        	response.put("message",
                	hasData ? "Latest available robot sensor readings" 
			: "No current sensor readings available");

        	response.put("distance", distance);
        	response.put("temperatureC", temperature);

        	response.put("objectDetected", distance == null ? null : snapshot.isObjectDetected());

        	ArmState reportedArm = publishedArmState.get();

        	response.put("armState", reportedArm == null ? "UNKNOWN" : reportedArm.name());

        	response.put("safetyState", temperature == null ? "UNKNOWN" 
				: snapshot.getSafetyState().name());

        	response.put("timestamp",
               		 hasData && snapshot.getTimestamp() != null
                        	? snapshot.getTimestamp().toString() : null);

        	return gson.toJson(response);
    	}
}

