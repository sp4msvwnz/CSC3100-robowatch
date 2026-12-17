# MQTT sensor message contract

The desktop dashboard connects to the broker at `tcp://localhost:1883` by
default and subscribes at QoS 1 to:

| Topic | Meaning |
|---|---|
| `robowatch/sensors/proximity` | Proximity reading |
| `robowatch/sensors/temperature` | Temperature reading in Celsius |

Each message must be a UTF-8 JSON object with one finite numeric `value` field:

```json
{"value": 39.0}
```

Negative proximity readings, non-finite values, malformed JSON, missing or
non-numeric `value` fields, and unknown topics are rejected and reported. A
rejected message does not refresh the sensor's freshness timestamp or replace
its last valid value.

The dashboard derives object detection from the current proximity reading and
configured pickup range. It counts transitions into the detected state, warns
when a current temperature is above the configured threshold, and shows stale
or unavailable readings when samples age or the broker disconnects. After a
broker disconnect, new samples are required before readings become current.

The Docker Compose simulator publishes normal and overheating temperatures
and toggles proximity between detected and out-of-range values so these states
can be observed without physical sensors.
