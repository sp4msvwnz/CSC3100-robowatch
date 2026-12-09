RoboWatch - User Story #6 | Robot Arm States

Project: CSC 3100 |  RoboWatch
Feature: #6 | Decide the Robot States and Transitions
Documentation Version: 1.0
Author: Diego Martinez Parra

## Overview

--------------------------------------------------------------------------------------------------

The purpose of this feature is to define the possible states of the simultaed RoboWatch robot arm and (of course) establish the limits, boundaries, or rules that the transition can offer as it moves in between states.

Moroever, 

The implementation emphasizes object-oriented design, including (not limited to):
- Abstractions
- Interface-based
- Responsabilities
- Dependencies management
- JUnit testing


# Issue #30 and #31 | Define Robot Arm States
    -- Write and Create a list[] of arm states

- Enum is implemented: 
    - `IDLE` | The arm should be waiting for an object.
    - `OBJECT_DETECTED` | An object has been detected and it change the status to ready.
    - `PICKING_UP` | The arm is picking up the object
    - `PLACING` | Now the arm is placing the object in the desired location
    - `STOPPED` | Now the arm is stopped and cannot continue with the other actions


> Defining the Allowed State Changes

For this particular task, We would define the five states of a robot: IDLE, OBJECT DETECTED, PICKING UP, PLACING, and STOPPED.
    Where each states encapsulates a reason or an action:
    - IDLE -> when the robot is in this state, it allows the robot to be ready or not ready to move to the following state
    - OBJECT DETECTED --> In this particular state the object is iteraring whether there is an object near by that the sensor can pick up, if the object is detected then the state would be ready to change to the following
    - PICKING UP --> in this state the robot is ready and beginning to pickup the object that was previously detected and that the IDLE was ready to change.
    - PLACING --> In this state the robot had already detected the object and then pickup the object, then the robot is going to place the object in the desired location
    - STOPPED --> the last state and the most obvious one because after placing the object, or not detecting any object, or no picking up, the IDLE would request immediate stopped, and then it woudl reset.

# Task 90 --> was a duplicate from #Task 31

Meaning, the allowed arm-state transitions were already executed and implemented as part of task #31; Implementation utilizes the ArmTransitionPolicy interface and TransitionsRules class to define and validate permitted state changes

--- Related files: 
- ArmTransitionPolicy.java
- TransitionsRules.java



# Issue #89 | Implement ArmState Enum
 -- create the ArmState Enum

In this particular issue: I would represent the five states using the Enum
Similarly, the implementation --> File: src/main/java/com/robowatch/arm/ArmState.java

    
# Issue #90 | Allowed Arm-state Transitions

 --- Define allowed Transitions

The transition rules were implemented through ArmTransitionPolicy and TransitionsRules as part of issue #31

# Issue 102 | ArmController Interface

-- ArmController interface & Robot Arm State

For this particular issue I defined a controller contract between the robot arm and requesting the changes to the robot's state which is very intersting and important to consider
The implementation is in File: src/main/java/com/robowatch/arm/ArmController.java

while the interface declases and defines some expected behavior.
Moreover, the ArmController also allows a future RobotArm implementation to manage the state internallity which validades back to the ArmTransitionPolicy


# Issue #92 | JUnit Testing
-- Add Junit test for Arm States

for this very other issue, I declare and verify that the correctness of the robot-arm state are consistent and also consistent with the state definitions and transition-validations of the expected behavior.

Test Files:
- src/test/java/com/robowatch/arm/ArmStateTest.java
- src/test/java/com/robotwatch/arm/TransitionsRulesTest.java

PSD: The project utilizes java 17 and JUnit 5.11.4
Which, allows to have access to the full maven test suite...

# UML Documentation 
    -- Document the Arm States and Transitions
For this issue: the UML diagram is documented using relationships between the robot-arm components and the behavior defined by the state-transition rules.
-- Class Diagram --

- ArmState - Enum
- ArmController - Controller interface
- ArmTransitionPolicy - Transition
- TransitionsRules - transition-validation

- State Machine Diagram - the state machine describes the five possible arm state and the permitted between them

### Class Diagram

![Story #6 UML Class Diagram](./class-diagram.jpg)





### Related Issues


- [#6 - Decide the Robot States](https://github.com/sp4msvwnz/CSC3100-robowatch/issue/6)

- [#31 - Allowed State CHanges](https://github.com/sp4msvwnz/CSC3100-robowatch/issue/31)

- [#89 - ArmState Enum](https://github.com/sp4msvwnz/CSC3100-robowatch/issue/89)

- [#91 - Documentation](https://github.com/sp4msvwnz/CSC3100-robowatch/issue/91)

- [#92 - JUnit testing](https://github.com/sp4msvwnz/CSC3100-robowatch/issue/92)

- [#102 - ArmController Interface](https://github.com/sp4msvwnz/CSC3100-robowatch/issue/102)

