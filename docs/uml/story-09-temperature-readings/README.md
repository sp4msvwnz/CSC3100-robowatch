
<h1 align="center">
    RoboWatch - User Story #9 | Publish Temperature Readings
</h1>

<p align="center">
    <i>Final Project | Per Scientiam Ad Potentiam</i>
</p>

$\color{#A3B18A}{\text{Project:}}$ CSC 3100 | RoboWatch

$\color{#A3B18A}{\text{Feature:}}$ #9 | Publish Temperature Readings

$\color{#A3B18A}{\text{Author:}}$ Diego Martinez Parra

$\color{#A3B18A}{\text{Technologies:}}$ Java 17 | Maven | JUnit 5 | MQTT | Docker

---

$\LARGE\color{#A3B18A}{\text{OVERVIEW}}$

The purpose of [Story #9](https://github.com/sp4msvwnz/CSC3100-robowatch/issues/9) is to publish simulated temperature readings through MQTT, including the measurement and its timestamp.

For this implementation, I focused on reusing the existing MQTT components while introducing timestamp validation and preservation.

> [!NOTE]
> The existing simulator and MQTT subscriber were reused to avoid duplicating functionality already implemented by my teammates.

---

### Task [#36 - Simulated Temperature Input](https://github.com/sp4msvwnz/CSC3100-robowatch/issues/36)

The existing simulator generates temperature measurements in Celsius.

$\Large\color{#7AA2F7}{\text{Requirements}}$

> [!IMPORTANT]
> - [x] Generate simulated temperature values.
> - [x] Support normal and high temperatures.
> - [x] Accept finite numerical measurements.
> - [x] Reject invalid temperature readings.
> - [x] Maintain compatibility with existing components.

---

### Task [#37 - Publish and Test Temperature Messages](https://github.com/sp4msvwnz/CSC3100-robowatch/issues/37)

I implemented timestamp-aware temperature messages and integrated them with the existing MQTT infrastructure.

$\Large\color{#F5C2E7}{\text{Message Format}}$

```json
{
  "value": 39.0,
  "timestamp": "2026-12-17T12:00:00Z"
}
```

| Attribute | Data Type | Responsibility |
|:----------|:---------:|:---------------|
| value | double | Temperature in Celsius |
| timestamp | Instant | Publisher timestamp in UTC |

$\Large\color{#7AA2F7}{\text{Implementation}}$

| Component | Responsibility |
|:----------|:---------------|
| `TemperatureMqttPayload` | Parse, validate and serialize JSON |
| `MqttSensorMessageHandler` | Route temperature MQTT messages |
| `MqttSensorSubscriber` | Receive and store validated measurements |
| `mqtt.RobotStatus` | Preserve temperature and publisher timestamp |
| `simulator.sh` | Publish readings with timestamps |

> [!NOTE]
> Legacy temperature messages remain supported. Proximity messages continue using their existing format.

---

$\LARGE\color{#A3B18A}{\text{VERIFICATION}}$

I used JUnit 5 and Maven to verify the implementation and confirm that the existing RoboWatch functionality was preserved.

$\Large\color{#7AA2F7}{\text{Testing Checklist}}$

- [x] Normal temperature messages.
- [x] High temperature messages.
- [x] Invalid temperatures and timestamps.
- [x] JSON serialization and parsing.
- [x] Publisher timestamp preservation.
- [x] Backward compatibility.
- [x] MQTT broker integration.
- [x] Complete Maven test suite.

$\Large\color{#F5C2E7}{\text{Verification Commands}}$

```bash
mvn clean test
mvn -Dtest=MqttSensorBrokerFlowIT test
```

**Results:**

- Maven: 60 tests executed, 0 failures, 1 skipped.
- MQTT integration: 1 test passed.
- Final result: `BUILD SUCCESS`.

> [!IMPORTANT]
> The Docker simulator successfully publishes timestamped temperature messages through the Mosquitto broker.

---

$\LARGE\color{#A3B18A}{\text{CURRENT LIMITATIONS}}$

The publisher timestamp is preserved in `mqtt.RobotStatus`. However, `SimulatedWorkflow` continues assigning its own processing timestamp.

The updated MQTT message contract also requires team review before merging.

---

$\LARGE\color{#A3B18A}{\text{CONCLUSION}}$

For Story #9, I implemented timestamped temperature messaging while reusing the existing MQTT infrastructure.

I also extended the subscriber and status model to preserve the original publisher timestamp without breaking legacy sensor messages.

Finally, I verified the implementation using JUnit 5, Maven, Docker, and live MQTT integration testing.

The implementation provides a validated and reusable approach for publishing temperature readings in the RoboWatch application.

