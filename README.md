# AddisPulse — Civic Dispatch & Report Console

AddisPulse is a modular Java OOP desktop application (JDK 17+, Java Swing) for civic service-report intake, tracking, field-worker dispatch, and resolution in Addis Ababa.

## Folder Structure

```text
AddisPulse/
├── README.md
└── src/com/addispulse/desk/
    ├── Main.java
    ├── contracts/
    │   ├── Dispatchable.java
    │   └── Reportable.java
    ├── exceptions/
    │   ├── AddisPulseException.java
    │   ├── DuplicateIdException.java
    │   ├── InvalidReportException.java
    │   └── UnauthorizedTransitionException.java
    ├── model/
    │   ├── ReportStatus.java
    │   ├── RoadReport.java
    │   ├── SafetyReport.java
    │   ├── ServiceReport.java
    │   └── UtilityReport.java
    ├── service/
    │   ├── DispatchEngine.java
    │   └── ReportRegistry.java
    └── ui/
        ├── MainFrame.java
        └── ReportFormPanel.java
```

## Compile & Run (JDK 17+)

From the `AddisPulse` project root directory:

### Linux / macOS
```bash
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out com.addispulse.desk.Main
```

### Windows (PowerShell)
```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d out $files
java -cp out com.addispulse.desk.Main
```

## Seeded Sample Reports

On startup, the application loads four Addis Ababa sample reports:
- `AP-1001` (`Road`, `OPEN`) — Deep potholes near ring road ramp (Bole Sub-City, near Edna Mall)
- `AP-1002` (`Utility` / Water, `DISPATCHED` to Abebe Bikila) — Main water pipe leakage flooding curb (Kazanchis, Tito Street)
- `AP-1003` (`Safety`, hazard 5/5, `OPEN`) — Fallen utility pole blocking pedestrian lane (Piassa, Churchill Avenue)
- `AP-1004` (`Utility` / Electricity, `OPEN`) — Intermittent street transformer outage (CMC, near Ayat Roundabout)

## Verification Checklist

- [ ] **Valid Submission**: Open the intake form, choose `Road Report`, `Utility Report`, or `Safety Report`, enter a unique ID (e.g., `AP-1005`), title, location, and valid domain value, then click **Submit Report**. Confirm a confirmation dialog appears and the new row appears in the table with status `OPEN`.
- [ ] **Duplicate ID Rejection**: Submit a report with an existing ID such as `AP-1001` (case-insensitive check). Confirm `DuplicateIdException` is caught and a user-friendly `Validation Error` dialog is shown without crashing or adding a duplicate row.
- [ ] **Validation Rejection**: Try submitting with a blank title/location, a negative pothole count (e.g., `-2`), or an out-of-range hazard level (e.g., `0` or `6`). Confirm `InvalidReportException` triggers a clear error dialog.
- [ ] **Invalid State Transition Rejection**: Select an `OPEN` report (e.g., `AP-1001`) and click **Resolve** or **Close** before dispatching. Confirm `UnauthorizedTransitionException` is caught and an `Action Not Permitted` dialog explains the illegal transition. Then test the legal sequence: **Assign / Dispatch** (`OPEN -> DISPATCHED`) → **Resolve** (`DISPATCHED -> RESOLVED`) → **Close** (`RESOLVED -> CLOSED`), and confirm clicking **Assign / Dispatch** again on a `CLOSED` report is rejected.
- [ ] **Polymorphic Table Rendering & Detail Card**: Confirm the center `JTable` displays `Road`, `Utility`, and `Safety` rows polymorphically via `Reportable.toSummaryRow()` with distinct category-specific `Severity` and `Est. Hours` calculations, and verify selecting each row updates the right detail panel using `formatDetailCard()`.
- [ ] **Filter & Search**: Test the **Status Filter** dropdown (`ALL`, `OPEN`, `DISPATCHED`, `RESOLVED`, `CLOSED`) and live **Search** box (by ID, title, location, category, or worker name).
