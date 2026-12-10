# Workflow integration test plan

Status: **Not run**. The broker configuration, sensor publishers, shared
status, dashboard wiring, pickup workflow, and MCP status integration are not
yet connected. No results below should be interpreted as passing.

Once those components are available, document their startup commands, topic
names, payloads, configured pickup range, temperature threshold, and staleness
interval here. Start the broker and application components, publish each
scenario, and record actual results before marking it passed.

| Scenario | Expected | Actual |
| --- | --- | --- |
| Valid proximity and temperature updates | Shared status and dashboard show both readings | Not run |
| Object in range and temperature at or below threshold | Simulated pickup is allowed | Not run |
| Object out of range | Pickup is rejected with a reason | Not run |
| Temperature above threshold | Pickup is rejected and warning is visible | Not run |
| Missing, stale, invalid, or disconnected sensor | Pickup is rejected; status is not shown as safe | Not run |
| Conditions become unsafe during pickup | Arm transitions to STOPPED | Not run |
| Query MCP after sensor updates | Current robot status is returned | Not run |

`RobotWorkflowIntegrationTest` contains disabled scenario markers so the
missing end-to-end coverage remains visible in test reports. Enable and replace
them with real assertions only when the corresponding components are wired.