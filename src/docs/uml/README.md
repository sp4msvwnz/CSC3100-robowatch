*/ UML READ ME */



## Robot Arm States

- Enum is implemented: 
    - `IDLE` | The arm should be waiting for an object.
    - `OBJECT_DETECTED` | An object has been detected and it change the status to ready.
    - `PICKING_UP` | The arm is picking up the object
    - `PLACING` | Now the arm is placing the object in the desired location
    - `STOPPED` | Now the arm is stopped and cannot continue with the other actions
