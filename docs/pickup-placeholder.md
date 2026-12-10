# Pickup safety placeholder

`PickupSafetyValidator` checks an externally supplied in-range condition and
current temperature against a caller-supplied threshold. Unknown or stale
conditions are rejected. The threshold is inclusive: only temperatures above
it are overheating under the default strategy. The validator reuses the
existing `TemperatureAlertStrategy` and accepts an alternative strategy when
the application has an explicitly defined policy.

The future workflow must check the result before starting pickup and call
`PickupSafetyMonitor.check` whenever safety conditions change. During pickup,
an unsafe result requests the existing `STOPPED` state and reports a failed
transition. Nothing here starts the arm, subscribes to sensors, or continuously
monitors conditions by itself.
