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

## #104 Temperature Status JSON Test

Ran `mvn -Dtest=TemperatureStatusTest test`. The test passed for an
85°C reading with a 75°C threshold. The JSON contained the expected
temperature, threshold, overheating flag, and arm status.

### MQTT Publisher Check #96

Started the Docker MQTT broker and subscribed to
`robowatch/sensors/temperature`. With a 75°C threshold, entering 85°C
in `TemperatureCli` reported `Overheating: true`. The subscriber received:

`robowatch/sensors/temperature {"value":85.0}`

Result: Passed.

Entered `abc` in TemperatureCli with the MQTT subscriber running.
The CLI reported invalid input, and the subscriber received no message.
Result: Passed.

### MQTT Publisher Integration Test #107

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
