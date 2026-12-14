<h1 align="center">RobotWatch - User Story #7 | Shared Robot States </h1>
<p align="center"> <i>Final Project | Per Scientiam Ad Potentiam</i>
</p>

Project: CSC 3100 | RoboWatch
Feature: #7 | Shared Robot States && Defining Safety/default States
Documentation Version: 1.0
Author: @Diego Martinez Parra
Technologies: _Java@17.0_ | _Maven_ | _JUnit @5.0_ | Astah UML

## Overview
----------------------------------------------------------------------------------------
> [!NOTE]
> The purpose of this feature is to create one **shared** representation of the RobotWatch Robot's current
> Information

Moreover,

For this particular story, I wanted to **establish** a consistent model that could represent
1. Robot's Distance
2. Robot's Temperature
3. Robot's Object Detection
4. Robot's Arm State
5. Robot's Safety State
6. Robot's Timestamp
Since it allows to have a more particular implementation of the _object_Oriented_ programming language, incl... moreover, the implmentation for this Story breaks down into
> - Abstraction --> The use of interfaces & enums
> - Observer design pattern
> - Junit Testing
> - UML documentation allowing to follow a scheme or plan.

---

### Issue  #32 | Create and Shared Robot Status Class
> [!NOTE]
> Task: Implement the shared robot information model
Which means, I introduced the `RobotStatus.java` class inside the `com.robowatch.common` package.
Therefore, 

#### Initial Robot Status

For this particular implementation, I decided to approach a different problem:
 - Create a robot status object that may or may not exist before any sensor readings that have been received. 
Which let me in a position where the possible solution is: 
    - Representation of unavailable distance and/or temperature readings rather than using the  conventional _0_ because **zero** can be a valid sensor measurement.
Therefore, 

- [x] <ins>Distance</ins> and <ins> temperature </ins> --> unavailable | **(null)**
- [x] <ins>Object Detection</ins> --> detection | **(false)**
- [x] <ins>Arm State</ins> --> **STOPPED**
- [x] <ins> Safety State</ins> --> **WARNING**
- [x] <ins>Timestamp</ins> --> **Need reading to deploy**

The purpose of this class was to represent the current robot information while keeping the data model separate from the communication in the _user-interface_ modeling.

##### Implementation File

`src/main/java/com/robowatch/RobotStatus.java`

##### Design - Status

During the implementation, I initially considering using ***final*** fields for my constant variables....
However, I opted to remove the ***final*** because the shared robot status needs to represent changing information as new reading becomes available... which could have conflict of interest.

Moreover, I can assure that taking this approach will allow me to have the existig status model to be updated without creatin an entirely new object for each reading.

Therefore, I created a helper function called `RobotStatusStore` that manages those changes!


---

### Issue #110 | Define _SafetyState_ and _SafeDafaultState_ 
> [!NOTE]
> Task: Define and state Safety Conditions and (of course) its initial robot Status values.
For this task, I decided to introduced the `SafetyState.java` enum.

##### Incrementatin File:

`src/main/java/com/robowatch/common/SafetyState.java`

##### SafetyStaste Enum

- [x] NORMAL - normal safety condition
- [x] WARNING - cautions | attention
- [x] STOPPED - stopped safety condition

##### Safe Default

I believed that it is also important to highlited that the model **does not assume** that the robvot is operating normally **just before the sensor info. becomes available**
For such reason, 

| Attribute | Default Val |
|:----------|:-----------:|
| Distance | null |
| Temperature | null |
| Object Detected | false |
| Arm State | STOPPED |
| Safety State | WARNING |
| Timestamp | null |

In this case I utilize the _null_ values because I decided to use **Double** rather than the conventional, primitive double for the sensor measurements. I believerd that this is important to realize because a numerical valye of 0.0 could represent an actual measurement, while **null** will establish this difference and eliminate any ambiguity.

---

### Issue #111 | Shared Robot Status
> [!NOTE]
> Task: Establish the common status model for RoboWatch components

I believed, this is the very most important class in the project because it focuses on **providing a consistent structure for representing the robot's information**.

Moreover, 

`RobotStatus.java` class is inteded to be reasubale for the _robot's information_ such as:
1. Sensor Processing
2. Robot-arm control
3. Safety Monitoring
4. Dashboard visualization
5. MQTT integration

- Rather than allowing each component to define... their state.... tehir attributes or methods.

---

### Issue #112 | Implement the Observer Design Pattern for Robot Status Updates
> [!NOTE]
> Task: Implement an interface-based notification implementation

This particular design pattern is im[portant because it introduces the the ***observer pattern*** to allow other components to **receive** notifications whenever the shared robot information changes.

<details>
    <summary><b>Related Files</b></summary>
- `src/main/java/com/robowatch/StatusObserver.java`
- `src/main/java/com/robowatch/RobotStatusStore.java`
</details>

##### `StatusObserver.java` - Interface

The implemented class `StatusObserver.java` is an interfacex that defines the relationship and the start point of the observer design pattern. How? Well, 
```
void onStatusChanged(RobotStatus status);
```
A method that allows the $\color{#BB9AF7}{\text{interface to receive status changes and update its displayed information}}$

For example, a _future dashboard_ could implement this interface to receive status changes and then following by updating its displayed information.

##### RobotStatusStore Class
The 
```diff
+ RobotStatusStore.java class manages the current
```
robot status and maintains a collection of registered observers.

Because of this I decided that the registered responsibilities must include:

1. Initialize the robot status
2. Registering observers -->  `addObserver()`
3. Removing observers --> `removeObserver()`
4. Returning the current status --> `getStatus()`
5. Updating status information --> `updateStatus()`
6. Notifying registered observers when occurs.

Similarly, I believed that it would lead

##### Observer Noti. Process

In this particular process/implementation I found that _the notification_ process sequence:
```diff
+ 1. New Information is supplied --> _RobotStatusStore_
+ 2. The store updates --> _RobotStatus_
+ 3. A copy of the is created
+ 4. The store gets a copy and then it registers the list
+ 5. Each observer receives the notification --> _onStatusChanged()_
```

##### Observer Design Pattern

For this particular, I choose the Observer Design pattern because I feel there is some components might needf to request particular information just to deterine whether something has changed. 
In this caase, the use of this pattern allows the store to notify registered components directly after receiving an update.
Moreover, 
`RobotStatusStore` depends on the `StatusObserver` interface rather than _Dashboard_ or other components

##### Synchronization
For this process, the store uses synchronization to protect access to the status and observer collection
which means, the observer will hafve the store's synchronized block.

---

## Verification

Therefore, after the implemention is executed --> We move foward with ***JUnitTesting***


 > JUnit will verify default values | Boundaries | States



### Issue #33 | JUnit Testing for Shared Robot Status
> [!NOTE]
> Task: verify the behavior of the shared robot status model
For This particular task, I implemented the JUnit testing for the specific `RobotStatus` to validate the _expected_ values.

Moreover,

##### Test File:

`src/test/java/com/robowatch/common/RobotStatusTest.java

meaning that the model will

##### Testing Objectives

- [x] Default initialization
- [x] Sensor measurements vals
- [x] Object Detection status
- [x] Arm State
- [x] Safety State
- [x] Timestamp
- [x] Status update --> `updateStatus()`

Again, the purppose of the following test is to confirm that the model produces --> _expected results_ before introducing integration with other components.



### Issue #112 | Observer Pattern JUnit Testing

##### Test File

`src/test/java/com/robowatch/common/RobotStatusStoreTest.java`

after implementing the observer design pattern, I implemented and came up with some testing additional from maven to verify the expected behavior of the status store.

#### Verification Cases

|Test | Expected Behavior |
|:----|:-----------------:|
| Initial status | The Store initializes w/ default status |
| Status Update | The store saves new info |
| Observer noti | Registered observers will receive an update |
| Observer Removal | Removed Observers stope receiving info |
| copy | Modufing a return object does not change the stored status |

All this type of test allow the implementation to compile suscessfuyll and allows to test the observer design pattern as a whole.

> [!TIP]
> the Testing verify the actual notification and state behavior


### Issue #113 | Connect Simulator to Shared Robot Status
> [!NOTE] 
> Task: PRepare the shared robot status for simulator integration

During this task, I implemented and investigated the existing project strucuture to identify where simulated sensor readings would enter
I realize that such implementation is needed such as:
- [] `MqttSensorSubscriber.java`
- [] `SensorMessageParser.java`
- [] `SensorReading.java`
- [] `docker-compose.yml`

Meaning that at this time, I deiced that those files are still missing such implementaiton in order to shared the robot status in real-live action.
Therefore
> [!IMPORTANT]
> I use Junit Testing to simulasted the updated information receiver that would be due to those files.

##### Integration

Rather than creating another mqtt subscriber or implemeting a simulator
> [!NOTE]
> Doing so, I could risk the duplication flag due that other memmber implementing such part.
Therefore, I decided to verify the satus-update implementation using simulated sensor readings
- **The use of JUnit Testing**

Moreover, this allowed me to continue testing the shared0robot status wihtout dupllicating functionality.

##### Simulated Reading Integration Test

##### Test File

`src/test/java/com/robowatch/common/RobotStatusIntegrationTest.java`

This integration test ***Simulates*** incoming values and sends them to `RobotStatusStore.java`
Therefore, 

it verifies that:
1. The current robot status contains the updated readings
2. The timestamp is preserved.
3. The registered observer receives the updated info.

---

### Issue #120 | UML | JavaDoc | README.md | Pull Request
> [!NOTE]
> Task: finalize the implementation documentation and prepare the PR.

For this task, I would focused on warpping up... documenting everythiong, adn prepare the architecture of the code to meet criteria, follow the current and update the UML, and verification evidence of the work.

Such documentation includes:

- [x] Updated UML Class Diagram
- [x] JavaDoc review
- [x] README documentation
- [x] Related GitHub Issues
- [x] JUnit and Maven Verification
- [x] Remaining IOmplementation dependencies
- [x] Request PR

Therefore,
_The goal is to ensure another developer can understand mu feature, locate my implementation files. amd reproduce the testing procedures without error_

---

### UML DOCUMETATION

--> I used **Astash** <-- to create my UML
Which, UML diagram documents the relationships and responsibilities involved in the shared rogot status implementation

##### Main UML

| Classes | UML Repr. | Responsibility|
|:--------|:---------:|:-------------|
| RobotStatus | Java class | Robot Infor. |
| SafetyState | Enum | Safety Conditions |
| ArmState | Enum | Robot-Arm-States |
| StatusObserver | Interface | Notification |
| RobotStatusStore | Java class | status && Observers |


### Class Diagram
![Story #7 UML Class Diagram](./Story%237.jpg)






<details>
<summary><b>Testing & Verification/b></summary>

### Project Requirements

- $\color{#7AA2F7}{\text{Java@17}}$
- $\color{#7AA2F7}{\text{Maven}}$
- $\color{#7AA2F7}{\text{JUnit@5}}$

***All Commands should be executed from the repository containing _pom.xml_***

<strong>1. Compile The Project </strong>
```bash
mvn compile 
```
<em>Expected Result</em>

<strong>BUILD SUCESS</strong>

<strong>2. Verify RobotStatus</strong>
```bash
mvn -Dtest=RobotStatusTest test
```
This will allow to check test associated with the shared robot status model

<strong>3. Verify RobotStatusStore</strong>
```bash
mvn -Dtest=RobotStatusStoreTest test
```
This will allow tests for observer registration, notification, removal, status updates and more

<strong>4. Verify Simulated Sensor integration</strong>
```bash
mvn -Dtest=RobotStatusIntegrationTest test
```
This test allows to verify that siulated readings update the shared robot status and allows the observer notifications

<strong>5. Execute the complete maven verification</strong>
```bash
mvn clean verify
```
<em>Expectated result</em>

<strong>BUILD SUCESS</strong>


</details>

#### Parent Issue
- [#7 - Create one Shared Robot Status](https://github.com/sp4msvwnz/CSC3100-robowatch/issue/7)

### Related GitHub Issues

- [#32 - Create the Shared Robot Status Class](https://github.com/sp4msvwnz/CSC3100-robowatch/issue/32)
- [#33 - Test the shared Robot Status](https://github.com/sp4msvwnz/CSC3100-robowatch/issue/33)
- [#110 - Define SafetyState & Safe Dafault State](https://github.com/sp4msvwnz/CSC3100-robowatch/issue/110)
- [#111 - Shared Robot Status](https://github.com/sp4msvwnz/CSC3100-robowatch/issue/111)
- [#112 - Implement Observer Pattern](https://github.com/sp4msvwnz/CSC3100-robowatch/issue/112)
- [#113 - Connect Simulator to Shared Robot Status](https://github.com/sp4msvwnz/CSC3100-robowatch/issue/113)
- [#120 - UML, JavaDoc, README, PR](https://github.com/sp4msvwnz/CSC3100-robowatch/issue/120)
- 
