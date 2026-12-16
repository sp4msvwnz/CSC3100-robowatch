<h1 align="center">
    RobotWatch - User Story #7 | Sensor Messaging 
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



---

### Task #34 - Sensor Message Information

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

