<h1 align="center">
    RobotWatch - User Story #8| Sensor Messaging 
</h1> 
<p align="center">
    <i><em>Final Project | Per Scientiam Ad Potentiam</em></i>
</p>

$\color{#A3B18A}{\text{Project:}}$ CSC 3100 | RoboWatch
$\color{#A3B18A}{\text{Feature:}}$ #8 | Create Sensor Messaging | Temperature & Proximity 
$\color{#A3B18A}{\text{Documentation Version:}}$ 1.0
$\color{#A3B18A}{\text{Author:}}$ @Diego Martinez Parra
$\color{#A3B18A}{\text{Technologies:}}$ _Java@17.0_ | _Maven_ | _JUnit@5.0_ | _Astah UML|

---

 $\LARGE\color{#A3B18A}{\text{OVERVIEW}}$

The purpose of User Story [#8 - Create Sensor Messsages in one Consistent Way](https://github.com/sp4msvwnz/CSC3100-robowatch/issue/8) is to provide a way to create and validate proximity and temperature sensor readins in the ***Robowatch Application***.
> [!NOTE]
>Previously, _Sensor Readings_ were intialize and validated within the _simulated workflows_. Now, the implementation in this story produces and introduces a ***builder*** design pattern so that the sensor readings follow the same creation process while reusing the existing validation logic. 

Moreover,

For this story, I wanted to focuses on
1. Abstraction --> Separate Responsibilities of _Sensor Menssage Creation_.
2. Reusability --> Use existing validation mehtods
3. Integration --> Connect and use Build Design Pattern
4. JUnit Testing --> Verify that everything compiles | Expected Behavior must passed
5. UML Docuemntation --> Represent connections | relationships | classes


---

### Task [#34 - Sensor Message Information](https://github.com/sp4msvwnz/CSC3100-robowatch/issue/34)
> [!NOTE]
> Task: Identify and implment the required representation of _proximity_ and _temperature_ sensor readings

After I reviewed the existing project, I came to realize and identify the `SensorReading.java` class, which was previously implemented with the _sensor information_

Therefore, I decided to reuse the implementation

$\Large\color{#F7768E}{\text{Sensor Information}}$

| Attribute | Data Type | Responsibility |
| :---------|:---------:|---------------:|
| value     | double    | Measurement    |
| Timestamp | Instant   | Time w/ sensor |

$\Large\color{#7AA2F7}{\text{Validarion Requirements}}$
> [!IMPORTANT]
> - [x] Proximity Measurements --> $\forall p \in P, \quad p \geq 0$
> - [x] Temperature Measurements --> $T \subsetqe \mathbb{R}$
> - [x] Sensor Measurements --> $\forall m \in M, \quad -\infty < m < \infty$
> - [x] Timestamps --> $\forall t \in S, \quad t \neq \text{null}$
> - [x] Invalid Sensor Readings --> $\forall r \in R, \quad \neg V(r) \implies \neg A(r)$

This approach allows the application to maintain consistency without really introducing clalsses but just refactoring

The MQTT topic names and serialized message format remain separate --> Verify the project's MQTT MEssage.
<details> 
    <summary><b>Mathematical Definitions</b></summary>
| Symbol | Definition |
| :-----:|:-----------|
|$P$ | Set of Proximity Measurements |
|$T$ | Set of temperature Measurements |
|$M$ | Set of Sensor Measurements |
|$S$ | Set of Timestamps |
|$R$ | Set of Sensor readings |
|$V(r)$ | Reading satisfies validationr equirements |
|$A(r)$ | Reading is accepted |
|$\foarll$ | Universal quantifier |
|$\in$ | Set ownsership |
|$\neg$ | Logical negation |
|$\implies$ | Logical implication |
|$\mathbb{R}$ | Set of real numbers |

</details>

---

### Task [#35 - Sensor Message Build() Design Pattern](https://github.com/sp4msvwnz/CSC3100-robowatch/issue/35)
> [!NOTE]
> I introduced the two builder classes inside the `com.robowatch.sensor` package | This allows to provide a consistent method for creating _sensor readings_ without changing the existing _validation_ behavior.

$\Large\color{F5C2E7}{\text{Implementation Files}}$

> - [] `src/main/java/com/robowatch/ProximityMessageBuilder.java`
> - [] `src/main/java/com/robowatch/sensor/TemperatureMessageBuilder.java`

Both builders provide a static `build()` method that receives a numerical measuremetn and a `Instant` timestamp.


$\Large\color{F5C2E7}{\text{ProximityMessageBuilder}}$

The purpose of this class is to create and validate proximity sensor readings while maintaining the existing validation behavior.

For this particular implementation, I decided to reuse `SensorDataValidator.proximity()` rather than implementing another validation method.

##### Implementation File

`src/main/java/com/robowatch/sensor/ProximityMessageBuilder.java`

##### Validation Requirements

> [!IMPORTANT]
> - [x] Proximity Measurements --> $p \geq 0$
> - [x] Numerical Values --> $\text{isFinite}(p) = \text{true}$
> - [x] Timestamp --> $t \neq \text{null}$
> - [x] Valid Reading --> Returns `SensorReading`

This implementation allows the builder to delegate the validation process to the existing `SensorDataValidator` class.

Moreover, this allows me to avoid duplicating validation methods while maintaining the same requirements for proximity readings.

$\Large\color{#F5C2E7}{\text{TemperatureMessageBuilder}}$

Similarly, I implemented the `TemperatureMessageBuilder` class to create and validate temperature readings.

For this particular implementation, I decided to reuse `SensorDataValidator.temperature()`.

##### Implementation File

`src/main/java/com/robowatch/sensor/TemperatureMessageBuilder.java`

##### Validation Requirements

> [!IMPORTANT]
> - [x] Temperature Measurements --> Finite real values, including negatives
> - [x] Numerical Values --> $\text{isFinite}(T) = \text{true}$
> - [x] Timestamp --> $t \neq \text{null}$
> - [x] Valid Reading --> Returns `SensorReading`

Unlike proximity measurements, negative temperatures are accepted because they may represent valid sensor measurements.

However, non-finite values and missing timestamps are rejected.

$\Large\color{#7AA2F7}{\text{Design Decision}}$

For this particular story, I decided to keep the implementation relatively simple.

Rather than introducing additional classes or duplicating the existing validation logic, both builders reuse the `SensorReading` record and `SensorDataValidator` methods.

Moreover, this implementation allows me to maintain a consistent method for creating sensor readings while preserving the existing project architecture.

---

### Task [#123 - Integrate Sensor Messages with Existing MQTT Components](https://github.com/sp4msvwnz/CSC3100-robowatch/issues/123)

> [!NOTE]
> Task: Connect the implemented sensor message builders with the existing RoboWatch sensor-processing workflow.

During this task, I investigated the existing project structure to determine where proximity and temperature sensor updates were being processed.

I identified two important classes:

1. `MqttSensorSubscriber.java`
2. `SimulatedWorkflow.java`

After reviewing their responsibilities, I realized that `SimulatedWorkflow.java` already processes sensor updates using the existing validation methods.

Therefore, I decided to integrate the new builders into this workflow rather than creating another MQTT subscriber or modifying another team member's implementation.

$\Large\color{#F5C2E7}{\text{Integration File}}$

`src/main/java/com/robowatch/integration/SimulatedWorkflow.java`

$\Large\color{#7AA2F7}{\text{Integration Process}}$

Previously, the workflow directly called `SensorDataValidator` to create proximity and temperature readings.

After implementing the new builders, the workflow now uses:

- `ProximityMessageBuilder.build()`
- `TemperatureMessageBuilder.build()`

Each builder validates the measurement and returns a `SensorReading` object.

The reading is then passed to the existing `SensorStatusTracker`.

##### Processing Flow

```text
MqttSensorSubscriber
         |
         v
SimulatedWorkflow
         |
         v
ProximityMessageBuilder / TemperatureMessageBuilder
         |
         v
SensorDataValidator
         |
         v
SensorReading
         |
         v
SensorStatusTracker
         |
         v
SensorSnapshot
```

$\Large\color{#7AA2F7}{\text{Integration Decision}}$

For this particular task, I believed that reusing the existing workflow was the most appropriate approach because it prevents unnecessary duplication of functionality already implemented by another team member.

Moreover, the implementation allows the new builders to work alongside the existing RoboWatch components.

> [!IMPORTANT]
> This integration uses the existing in-memory subscriber. It does not establish a live MQTT broker connection or implement JSON message serialization.

---

$\LARGE\color{#A3B18A}{\text{VERIFICATION}}$

After completing the implementation, I proceeded with ***JUnit 5 Testing*** to verify the expected behavior of the sensor message builders.

### Task #35 | JUnit Testing for Sensor Message Builders

> [!NOTE]
> Task: Verify the creation and validation of proximity and temperature sensor readings.

For this particular task, I implemented dedicated tests to verify that valid readings were created correctly and invalid measurements were rejected.

$\Large\color{#F5C2E7}{\text{Test Files}}$

- `src/test/java/com/robowatch/sensor/SensorDataValidatorTest.java`
- `src/test/java/com/robowatch/sensor/SensorMessageBuilderTest.java`

$\Large\color{#7AA2F7}{\text{Testing Objectives}}$

- [x] Verify valid proximity readings.
- [x] Verify valid temperature readings.
- [x] Accept negative temperature measurements.
- [x] Reject negative proximity measurements.
- [x] Reject invalid values such as NaN and infinity.
- [x] Reject missing timestamps.
- [x] Verify timestamp preservation.
- [x] Verify compatibility with the existing application.

##### Verification Cases

| Test | Expected Behavior |
|:-----|:------------------|
| Valid Proximity | Creates a `SensorReading` object |
| Valid Temperature | Creates a `SensorReading` object |
| Negative Proximity | Throws `IllegalArgumentException` |
| Invalid Numerical Values | Throws `IllegalArgumentException` |
| Missing Timestamp | Throws `NullPointerException` |
| Timestamp Preservation | Maintains the provided `Instant` |

All dedicated builder tests passed successfully.

Moreover, I executed the complete Maven test suite to ensure that the implementation did not introduce unexpected problems into the existing RoboWatch application.

<details>
<summary><b>Testing & Verification</b></summary>

### Project Requirements

- $\color{#7AA2F7}{\text{Java 17}}$
- $\color{#7AA2F7}{\text{Maven}}$
- $\color{#7AA2F7}{\text{JUnit 5}}$

***All commands should be executed from the repository containing `pom.xml`.***

#### 1. Compile the Project

```bash
mvn clean compile
```

**Expected Result:** BUILD SUCCESS

#### 2. Verify Sensor Data Validation

```bash
mvn -Dtest=SensorDataValidatorTest test
```

This verifies the existing validation requirements for proximity and temperature measurements.

#### 3. Verify Sensor Message Builders

```bash
mvn -Dtest=SensorMessageBuilderTest test
```

This verifies the creation of valid sensor readings and the rejection of invalid measurements.

#### 4. Execute Complete Maven Testing

```bash
mvn clean test
```

**Expected Result:** BUILD SUCCESS

> [!TIP]
> Both the dedicated JUnit tests and the complete Maven test suite passed during local verification.

</details>

---

### Task [#124 - UML | JavaDoc | README.md | Pull Request](https://github.com/sp4msvwnz/CSC3100-robowatch/issues/124)

> [!NOTE]
> Task: Finalize the implementation documentation and prepare the feature for the pull request.

For this particular task, I focused on documenting the implementation and verifying that other developers could understand how the sensor message builders work.

Moreover, the documentation includes the implementation files, class relationships, integration process, validation requirements, and verification results.

$\Large\color{#7AA2F7}{\text{Documentation Checklist}}$

- [x] Sensor message builders implemented.
- [x] Validation requirements documented.
- [x] Dedicated JUnit tests implemented.
- [x] Builders integrated into the simulated workflow.
- [x] Maven compilation passed.
- [x] Complete Maven test suite passed.
- [x] README documentation prepared.
- [ ] Final UML diagram reviewed against the implementation.
- [ ] Pull request created.

The goal is to ensure that another developer can locate the implementation files, understand the responsibilities of each component, and reproduce the testing procedures.

---

$\LARGE\color{#A3B18A}{\text{UML DOCUMENTATION}}$

For this particular story, I used ***Astah UML*** to design and document the relationships between the sensor components.

The UML diagram represents the structure of the sensor message implementation and the responsibilities of the existing classes.

$\Large\color{#F5C2E7}{\text{Main UML Components}}$

| Class | UML Representation | Responsibility |
|:------|:-------------------|:---------------|
| ProximityMessageBuilder | Java Class | Creates validated proximity readings |
| TemperatureMessageBuilder | Java Class | Creates validated temperature readings |
| SensorDataValidator | Java Class | Validates sensor measurements |
| SensorReading | Java Record | Stores values and timestamps |
| SimulatedWorkflow | Java Class | Processes sensor updates |
| SensorStatusTracker | Java Class | Tracks sensor readings and their status |

### Class Diagram

![Story #8 UML Class Diagram](./UML-8.jpg)

> [!NOTE]
> The final UML diagram should reflect the actual Java implementation, including the builder classes and their relationships with the existing sensor components.

---

$\LARGE\color{#A3B18A}{\text{CURRENT LIMITATIONS}}$

Although the sensor message builders have been implemented and integrated into the simulated workflow, some functionality remains outside the verified scope of Story #8.

The current implementation creates validated Java sensor readings.

However, the builder classes do not serialize JSON messages or establish a connection to an MQTT broker.

The existing subscriber provides an in-memory update mechanism.

Additionally, the workflow assigns timestamps when sensor updates are processed rather than receiving timestamps through the subscriber's numerical input methods.

$\Large\color{#F7768E}{\text{Remaining Dependencies}}$

- [ ] Live MQTT broker communication.
- [ ] MQTT topic subscriptions.
- [ ] JSON message serialization and parsing.
- [ ] End-to-end verification of publisher-provided timestamps.

> [!WARNING]
> The implementation has been verified with simulated sensor updates. Complete MQTT communication must be verified separately against the project's message contract and transport implementation.

The project's separate contract documentation is located at:

`docs/mqtt-message-contract.md`

---

$\LARGE\color{#A3B18A}{\text{RELATED GITHUB ISSUES}}$

#### Parent Issue

[#8 - Create Sensor Messages in One Consistent Way](https://github.com/sp4msvwnz/CSC3100-robowatch/issues/8)

### Related Tasks

| Issue | Description |
|:------|:------------|
| [#34](https://github.com/sp4msvwnz/CSC3100-robowatch/issues/34) | Define Proximity and Temperature Message Information |
| [#35](https://github.com/sp4msvwnz/CSC3100-robowatch/issues/35) | Create and Test Sensor Message Builders |
| [#99](https://github.com/sp4msvwnz/CSC3100-robowatch/issues/99) | UML Documentation |
| [#123](https://github.com/sp4msvwnz/CSC3100-robowatch/issues/123) | Integrate Sensor Messages with Existing MQTT Components |
| [#124](https://github.com/sp4msvwnz/CSC3100-robowatch/issues/124) | Verify and Document Story #8 |

---

$\LARGE\color{#A3B18A}{\text{CONCLUSION}}$

For Story #8, I implemented a consistent method for creating proximity and temperature sensor readings using two reusable builder classes.

Moreover, I reused the existing `SensorDataValidator` and `SensorReading` components to maintain consistency and avoid duplicating functionality.

I also integrated the builders into the existing `SimulatedWorkflow` without modifying my teammates' MQTT subscriber implementation.

Finally, I verified the implementation using JUnit 5 and Maven, with all tests passing successfully.

The implementation provides a consistent foundation for creating and validating sensor readings while preserving the existing RoboWatch architecture.

Further MQTT transport and message-format integration remains separate from the functionality verified in this story. 


---
#### Proximity Message
    - Value: double - Proximity Measurement
    - ReceiveAt: instant - Timestamp
    - Must be finite
    - Timestamp =/ null

#### Temperature Message
    - Value: double - temperature measurement
    - ReceiveAt: instant - Timestamp
    - Must be finite, negative values are allowed
    - Timestamp =/ NULL

### Existing implementation

    - SensorReading.java:: alreeady stores sensor values and timestamps
    - SensorDataValidator.java : already provides seprate validation methods for proximity and temperature
    - Reused 

### Proposed MQTT format
    - JSON --> Value | Timestamp
    - Sensor type (identified) by the MQTT

### Pending 
    - MQTT topic names
    - JSON field names | timestamp and its semantics
    - Measurements units

