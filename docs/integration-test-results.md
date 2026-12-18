# Simulated workflow and MQTT dashboard

The manual workflow described here uses in-memory samples. The broker-backed
dashboard and Docker test simulator are documented in the root README and
[MQTT message contract](mqtt-message-contract.md). Neither simulator uses
physical sensors or controls real hardware.

## Run the window

With Java 17 or newer and Maven installed:

```sh
mvn compile
java -cp target/classes com.robowatch.integration.SimulatedWorkflowApp 40 10 30
```

The arguments are the temperature threshold in Celsius, the maximum pickup
distance, and the number of seconds before a reading becomes stale. These
example values are not real-world safety limits.

Click **Connect simulation**, enter a proximity and temperature, and send each
value. For example, with the arguments above, `5` and `30` allow a simulated
pickup; `15` is out of range and `41` is overheating. Click **Request simulated
pickup** to check the conditions. Disconnecting or allowing readings to become
stale stops an active simulated pickup. Resetting the stopped arm does not make
unsafe readings safe.

On this Mac, if Maven uses the Homebrew JDK whose font library fails to load,
select the installed Temurin JDK first:

```sh
export JAVA_HOME="$(/usr/libexec/java_home -v 25)"
export PATH="$JAVA_HOME/bin:$PATH"
```

## Workflow behavior

Manual samples pass through the observable in-memory subscriber. A shared
snapshot tracks each reading, freshness, connection, detection, and event
count. The dashboard and pickup checks use the same temperature strategy.
The workflow checks safety after updates and on a periodic timer, and rejects
unknown or stale data. Identical repeated samples refresh their timestamps.
After a disconnection, both sensors need new readings. A detection after
unknown or stale proximity starts a new detection event.

The timer is best-effort: JVM scheduling can delay a check, so this simulation
must not be used to protect hardware. Window closure stops the timer and
removes the observer.

## Actual verification results

Re-verified on 2026-12-17 with Temurin Java 25:

| Command | Result |
|---|---|
| `mvn --batch-mode --no-transfer-progress test` | Passed: 87 tests, 0 failures, 0 errors, 2 skipped |
| `mvn --batch-mode --no-transfer-progress -Dtest=PickupSafetyTest,SensorStatusTrackerTest,DashboardPanelTest,RobotWorkflowIntegrationTest test` | Passed: 18 tests, 0 failures, 0 errors, 2 skipped; covered unsafe pickup changes, stale/unavailable data, and connection loss |
| `docker compose -f Dockerfile/docker-compose.yml up -d --force-recreate --wait` | Passed: broker healthy and simulator running from the current script |
| `mvn --batch-mode --no-transfer-progress -Dtest=MqttSensorBrokerFlowIT test` | Passed: 1 test; Docker simulator MQTT messages, publisher timestamp, warning, and detection count reached the Swing dashboard panel |
| `docker compose -f Dockerfile/docker-compose.yml config` | Passed |
| `sh -n Dockerfile/simulator.sh` | Passed |
| MCP initialize plus `tools/call` for `getRobotSafetyStatus` against the live broker | Passed: returned `distance: 5.0`, `temperatureC: 41.0`, `objectDetected: true`, and `safetyState: STOPPED` from a live MQTT update |

The JUnit suite covers JSON parsing and routing, invalid-message handling,
dashboard readings and warnings, detection transitions/counts, stale readings,
and subscriber-connection loss. The two skipped tests are the placeholder for
an externally hosted MCP integration and a visible-window test that is skipped
in headless mode. The local MCP server itself was verified manually with a real
MCP initialize and tool call after it had consumed live broker messages.
`MqttSensorBrokerFlowIT` observed live sensor messages through the MQTT client,
workflow, and Swing dashboard panel in headless mode. The visible JFrame was not
visually inspected.

| Scenario | Expected | Actual |
| --- | --- | --- |
| Valid MQTT payloads | Current proximity and temperature reach the dashboard | Passed in live Docker simulator integration test |
| Detection and threshold changes | Detection event count increments; above-threshold temperature warns | Passed in live Docker simulator integration test |
| Safe in-range pickup | Pickup enters `PICKING_UP` | Passed in `RobotWorkflowIntegrationTest` |
| Out-of-range or unsafe temperature | Pickup is rejected and reports the reason | Passed in `PickupSafetyTest` and `RobotWorkflowIntegrationTest` |
| Conditions change during pickup | Active pickup enters `STOPPED` | Passed for overheating, stale readings, and connection loss |
| Stale or missing sensor data | Last reading is marked stale or unavailable, and pickup is blocked | Passed in focused JUnit workflow/dashboard tests |
| Subscriber connection loss | Dashboard shows disconnected; readings become unavailable; active pickup stops | Passed in `RobotWorkflowIntegrationTest` and `DashboardPanelTest` |
| Malformed message | Last valid reading remains unchanged | Passed in parser, handler, and subscriber tests |
| Docker broker + simulator + Swing dashboard panel | Live MQTT updates reach rendered dashboard state | Passed by `MqttSensorBrokerFlowIT` |
| Local MCP tool | Current robot status is returned after MQTT updates | Passed with a real MCP `tools/call` against the running local server |
