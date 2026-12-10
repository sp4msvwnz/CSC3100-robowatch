# Sensor reliability placeholder

Use one `SensorStatusTracker` per sensor and provide a positive staleness
interval. Validate incoming values with the appropriate `SensorDataValidator`
method before accepting them. Invalid and out-of-order values are rejected
without replacing the last reading. Readings are stale at the interval boundary;
missing readings, disconnected sensors, and future-dated readings are unavailable.

The transport must supply the receipt time and connection state, and consumers
must block pickup unless both required readings are current. MQTT parsing,
dashboard wiring, and automatic connection monitoring are not implemented here.

`SensorSnapshot` is the shared point-in-time contract for the integrated
workflow. The tracker can be cleared on connection loss so a reconnect cannot
make an old reading current without receiving a new sample.
