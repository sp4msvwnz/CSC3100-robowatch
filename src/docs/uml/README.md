*/ UML READ ME */



## Robot Arm States

- Enum is implemented: 
    - `IDLE` | The arm should be waiting for an object.
    - `OBJECT_DETECTED` | An object has been detected and it change the status to ready.
    - `PICKING_UP` | The arm is picking up the object
    - `PLACING` | Now the arm is placing the object in the desired location
    - `STOPPED` | Now the arm is stopped and cannot continue with the other actions





# Task 31 -> Defining the Allowed State Changes

For this particular task, We would define the five states of a robot: IDLE, OBJECT DETECTED, PICKING UP, PLACING, and STOPPED.
    Where each states encapsulates a reason or an action:
    - IDLE -> when the robot is in this state, it allows the robot to be ready or not ready to move to the following state
    - OBJECT DETECTED --> In this particular state the object is iteraring whether there is an object near by that the sensor can pick up, if the object is detected then the state would be ready to change to the following
    - PICKING UP --> in this state the robot is ready and beginning to pickup the object that was previously detected and that the IDLE was ready to change.
    - PLACING --> In this state the robot had already detected the object and then pickup the object, then the robot is going to place the object in the desired location
    - STOPPED --> the last state and the most obvious one because after placing the object, or not detecting any object, or no picking up, the IDLE would request immediate stopped, and then it woudl reset.

# Task 90 --> was a duplicate from #Task 31

Meaning, the allowed arm-state transitions were already executed and implemented as part of task #31; Implementation utilizes the ArmTransitionPolicy interface and TransitionsRules class to define and validate permitted state changes

