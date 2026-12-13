RobotWatch - User Story #7 | Shared Robot States

Project: CSC 3100 | RoboWatch
Feature: #7 | Shared Robot States && Defining Safety/default States
Documentation Version: 1.0
Author: @Diego Martinez Parra

## Overview
----------------------------------------------------------------------------------------


### Initial Robot Status

For this particular implementation, I decided to approach a different problem:
 - Create a robot status object that may or may not exist before any sensor readings that have been received. 
Which let me in a position where the possible solution is: 
    - Representation of unavailable distance and/or temperature readings rather than using the      conventional _0_ because **zero** can be a valid sensor measurement.
Therefore, 

- [x] <ins>Distance</ins> and <ins> temperature </ins> --> unavailable | **(null)**
- [x] <ins>Object Detection</ins> --> detection | **(false)**
- [x] <ins>Arm State</ins> --> **STOPPED**
- [x] <ins> Safety State</ins> --> **WARNING**
- [x] <ins>Timestamp</ins> --> **Need reading to deploy**

---

### Verification

Therefore, after the implemention is executed --> We move foward with ***JUnitTesting***
  > JUnit will verify default values | Boundaries | States

