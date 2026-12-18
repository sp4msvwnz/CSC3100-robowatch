# Temperature Monitoring

## Temperature Threshold Check

The simulator CLI accepts a temperature threshold at startup and reads simulated
temperatures in Celsius. `SafetyMonitor` checks each reading and reports overheating
when the reading is strictly above the threshold.

- `TemperatureCli` reads input and displays the result.
- `SafetyMonitor` stores the threshold and delegates the comparison.
- `TemperatureAlertStrategy` defines the comparison interface.
- `ThresholdAlertStrategy` implements the rule `temperatureC > thresholdC`.

## Expected Behavior

With a 75°C threshold:

| Reading | Overheating |
|---|---|
| 74°C | `false` |
| 75°C | `false` |
| 85°C | `true` |

This is the expected result, but the actual result is pending.

## #94 Threshold Test Results

Ran 'mvn -Dtest=SafetyMonitorTEst test'. All 3 tests passed. With a 75°C threshold, 74°C and 75°C returned `false`, and 85°C returned `true`.

### #95 — Stop the Simulated Arm on Overheating

`SafetyMonitor` checks the temperature against the configured threshold.
When a current reading exceeds the threshold, it requests that the arm
controller transition to `STOPPED`.

With a 75°C threshold, the #106 tests verified that 74°C and 75°C
requested no stop, while 85°C requested one stop. They also verified
that an already-stopped arm receives no additional stop request.

### #96 — Publish Temperature Readings through MQTT

`TemperatureCli` can publish valid Celsius readings to
`robowatch/sensors/temperature`. The message contains a numeric `value`
field, following the team's MQTT contract.

Manual verification confirmed that an 85°C reading reached an MQTT
subscriber as `{"value":85.0}`. Invalid input such as `abc` was rejected
without publishing a message.

### #97 — Overheating Response Test Results

- Threshold and stop-request tests passed for readings below, at, and
  above the 75°C threshold.
- `OverheatingWorkflowIT` passed with an 85°C reading sent through the
  Docker MQTT broker. The test observed the simulated arm in `STOPPED`
  and the Swing dashboard panel showing the overheating warning.
- `mvn test` on the latest `main` reported 83 tests, 0 failures,
  0 errors, and 2 skipped.

Pending: visual verification of the Docker simulator and dashboard with Omar.


## #104 Temperature Status JSON Test

Ran `mvn -Dtest=TemperatureStatusTest test`. The test passed for an
85°C reading with a 75°C threshold. The JSON contained the expected
temperature, threshold, overheating flag, and arm status.


### #107 MQTT Publisher Integration Test 

Ran `mvn -Dtest=MqttTemperaturePublisherIT test` with the Docker MQTT
broker running. The test passed and confirmed that the publisher sent
`{"value":85.0}` to `robowatch/sensors/temperature`.

Result: 1 test, 0 failures, 0 errors.

### Overheating Stop Tests #106

Ran `mvn -Dtest=OverheatingStopTest test`.

With a 75°C threshold, 74°C and 75°C requested no stop, while 85°C
requested one stop and changed the test arm to STOPPED. A second test
confirmed that an already-stopped arm receives no additional stop request.

Result: 2 tests passed, 0 failures, 0 errors

### Overheating Workflow Integration Test #108

Ran `mvn -Dtest=OverheatingWorkflowIT test` with the Docker MQTT broker
running. Sent an 85°C reading from a one-off simulator container with
the threshold set to 75°C. The test observed the simulated arm in
STOPPED and the Swing dashboard panel showing the overheating warning.

Result: 1 test passed, 0 failures, 0 errors.


### #97 — Overheating Response Test Results
Threshold and stop-request tests passed for readings below, at, and
above the 75°C threshold.
`OverheatingWorkflowIT` passed with an 85°C reading sent through the
Docker MQTT broker. The test observed the simulated arm in `STOPPED`
and the Swing dashboard panel showing the overheating warning.
`mvn test` on the latest `main`: 83 tests, 0 failures, 0 errors,
and 2 skipped.

Pending: visual verification of the Docker simulator and dashboard with Omar.

### Full Maven Test Suite

Ran `mvn test` on the latest `main`: 83 tests, 0 failures,
0 errors, and 2 skipped.
