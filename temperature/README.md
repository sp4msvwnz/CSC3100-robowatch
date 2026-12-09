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



## Test Plan

All cases are pending

### #94 — Check the temperature threshold

Run the simulator CLI with a 75°C threshold.

| Reading | Expected overheating result |
|---|---|
| 74°C | `false` |
| 75°C | `false` |
| 85°C | `true` |

### #95 — Stop the simulated arm

Start each case with the arm in a fresh state and the threshold set to 75°C.

| Reading | Expected behavior |
|---|---|
| 74°C | No stop request. The arm state stays the same. |
| 75°C | No stop request. The arm state stays the same. |
| 85°C | The temperature monitor requests a stop and the arm controller reports `STOPPED`. |

The `STOPPED` result will be verified once the arm controller is integrated.

### #96 — Publish temperature status through MQTT

Each valid reading should publish a JSON message to `robot/sensors/temperature`.
Use sample arm states to check the payload while the controller is in development.

| Input | Expected payload |
|---|---|
| 74°C reading, 75°C threshold, arm `IDLE` | `temperatureC` is `74.0`, `thresholdC` is `75.0`, `overheating` is `false`, and `armStatus` is `"IDLE"`. |
| 85°C reading, 75°C threshold, arm `STOPPED` | `temperatureC` is `85.0`, `thresholdC` is `75.0`, `overheating` is `true`, and `armStatus` is `"STOPPED"`. |
| Invalid input such as `abc` | The CLI reports invalid input and publishes no temperature message. |

### JUnit 5 Verification

Use a test stop action that counts stop requests and a test MQTT publisher
that saves each message for inspection.

Set the threshold to 75°C. Check that 74°C and 75°C publish normal temperature
updates without requesting a stop. Check that 85°C requests one stop and
publishes an overheating alert with the arm status set to `STOPPED`.

Run `mvn test` after adding the tests and record the results here.
