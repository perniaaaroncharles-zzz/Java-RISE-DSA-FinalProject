# UniLost

UniLost is a Java Swing lost-and-found manager for the Marinduque State University
desk administrator. It uses custom linked stacks for active records, resolved
and deleted history, traversal buffers, undo history, item-card traversal, and
the graph's count series. Application record and statistics data are not stored
in arrays or Java collection classes.

## Run

Compile and launch from the project directory with a Java Development Kit:

```powershell
javac -sourcepath src -d bin src\App.java
java -cp bin App
```

Sign in with the configured administrator credentials:

- Username: `Admin`
- Password: `javarise`

## Using the application

- Add LOST or FOUND reports with reporter, item, category, and area details.
- Choose a college and its program from linked dropdowns; report date and time
  are recorded automatically when the report is submitted.
- Before saving, UniLost suggests opposite-type reports with a similar item
  name or description and/or matching category so staff can check for a match.
- Upload an item photo in the report form. Images are copied to `unilost_images`.
- Search item names and descriptions, or filter by exact category and status.
- Browse the dashboard tiles to view each item's photo and full report details.
- Search and filter as you type, and switch the persistent weekly/monthly
  lost-and-returned chart on the dashboard.
- The All items page contains active LOST and FOUND reports with a report-type
  selector; Returned history contains only reports whose status is Returned.
- Item tiles show report details on the left and the item photo on the right;
  select a tile to expand its full details.
- Add and edit reports in the main workspace without opening a separate modal
  window.
- Move resolved items to returned history, or deleted reports to deleted history.
- Use **Undo** to reverse the latest record edit, status change, or deletion.
- **Clear history** permanently clears returned and deleted records after
  administrator password confirmation.

Records in the active, returned, and deleted stacks are saved to
`unilost_data.csv` when the application closes and reloaded on the next launch.
Keep the CSV file and `unilost_images` folder in the same working directory
when moving the application data.

The UniLost branding image is loaded from `assets\unilost-logo.png`.
