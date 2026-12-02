Individual responsibilities

Design, implement, and test the Java Swing dashboard and MQTT subscriber subsystem. Display live proximity and temperature readings, object detection counts, robot status, and safety alerts. Support pickup safety checks, unreliable sensor handling, and end-to-end integration testing.

GitHub: sp4msvwnz/CSC3100-robowatch | 5 features • 24 tasks • 17 story points. All five features are marked Todo in the supplied screenshots.

#2 | Display Live Sensor Status and Safety Alerts on the Operator Dashboard

High priority  •  3 story points  •  0/5 tasks complete

Provide a centralized Swing dashboard for live readings, detection counts, and warnings.

#61  Connect the Dashboard to MQTT Sensor Topics
Receive proximity and temperature updates without refreshing.

#62  Display Object Detection Status and Count
Show current detection status and count detection events.

#63  Display Temperature Safety Warnings
Show an overheating warning above the configured threshold.

#64  Show Missing Sensor Data and Connection States
Indicate unavailable readings and connection loss.

#65  Test Dashboard Updates and Alerts
Use JUnit 5 to test message handling, counts, and warnings.


#20 | Subscribe to MQTT Sensor Messages

High priority  •  3 story points  •  0/5 tasks complete

Receive live proximity and temperature readings and update shared robot status.

#59  Show Missing Sensor Data and Connection States
Expose missing readings and connection state.

#80  Implement MQTT Topic Subscriptions
Connect and subscribe to both sensor topics.

#81  Parse and Validate MQTT Messages
Check required fields and values; reject malformed messages.

#82  Update Shared Robot Status
Apply valid readings and make updates available to the dashboard.

#83  Test MQTT Sensor Subscriptions
Test valid and malformed messages and status updates.

#21 | Prevent Pickup When Conditions Are Unsafe

High priority  •  3 story points  •  0/4 tasks complete

Allow pickup only when an object is in range and temperature is safe.

#71  Implement Pickup Safety Validation
Reject unsafe or unknown conditions before pickup.

#72  Implement Pickup Rejection Feedback
Report the reason for rejected requests.

#73  Handle Unsafe Conditions During Pickup
Enter the defined safe state if conditions become unsafe.

#74  Test Pickup Safety Logic
Test allowed and rejected pickups and changing conditions.


#22 | Handle Missing or Invalid Sensor Data

High priority  •  3 story points  •  0/5 tasks complete

Ensure unreliable sensor data is never mistaken for a safe condition.

#75  Implement MQTT Sensor Data Validation
Preserve the last valid reading when messages are invalid or incomplete.

#76  Implement Sensor Data Status Tracking
Track current, stale, and unavailable readings.

#77  Display Sensor and Connection Warnings
Show stale readings and MQTT connection loss.

#78  Prevent Pickup Using Unreliable Sensor Data
Block pickup when required readings are stale or unavailable.

#79  Test Missing and Invalid Sensor Data
Test malformed messages, stale readings, and connection loss.

#23 | Test the Full Robot Workflow

High priority  •  5 story points  •  0/5 tasks complete

Confirm sensors, shared status, dashboard, pickup workflow, and MCP tool work together.

#66  Set Up the Integration Testing Environment
Start the MQTT broker and required components.

#67  Verify Sensor Data and Dashboard Updates
Publish readings and verify shared status and GUI updates.

#68  Verify Pickup and Safety Conditions
Test safe pickup and rejection for unsafe conditions.

#69  Verify MCP Tool Integration
Confirm the local tool returns current robot status.

#70  Document Integration Test Results
Record expected and actual results for each scenario.

Implementation and testing notes

Reuse message validation across #20 and #22, and coordinate connection warnings across #2, #20, and #22 to avoid duplicate implementation. Integrate safety checks before completing the full workflow test (#23).

Foundation checkpoint (Dec. 2–3): demonstrate Docker sensor messages, live Swing updates, adjustable temperature threshold, and current MCP status. Use Maven, JUnit 5, GitHub Actions, and teammate-reviewed pull requests; each team member submits at least two substantive PRs.