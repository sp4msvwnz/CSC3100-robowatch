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
