# UniLost

UniLost is a Java Swing lost-and-found manager for the Marinduque State University
desk administrator. It uses custom linked stacks for active records, resolved
and deleted history, traversal buffers, undo history, item-card traversal, and
the graph's count series. Application record and statistics data are not stored
in arrays or Java collection classes.

## Run

Install a Java Development Kit (JDK 8 or newer), then extract the downloaded ZIP
and run the launcher from the extracted project folder:

- **Windows:** double-click `UniLost.bat`.
- **macOS/Linux:** run `sh run.sh` in a terminal.

The launchers locate Java from `JAVA_HOME` or `PATH` and compile the included
sources before starting. If Java is not found, install a JDK and try again.

Sign in with the configured administrator credentials:

- Username: `Admin`
- Password: `javarise`

## Using the application

- Add LOST or FOUND reports with reporter, item, category, and area details.
- Choose a college and its program from linked dropdowns; report date and time
  are recorded automatically when the report is submitted.
- Before saving, UniLost checks reports for matching names, descriptions,
  categories, and locations, then shows possible matches with photo thumbnails.
- Upload an item photo in the report form. Images are copied to `unilost_images`.
- Search item names and descriptions, or filter by exact category and status;
  status filters include Lost, Found, and Returned.
- Browse the All items page to view each item's photo and full report details.
- Search active reports from the dashboard by item, description, location,
  category, report type, reporter, or contact; matching reports replace the
  analytics view while searching. Filter by category, status, and report date.
- Switch the weekly/monthly lost-and-returned analytics chart on the dashboard.
- Review active, lost, found, and returned counts, the returned-item rate, and
  a live local clock on the dashboard.
- The All items page contains active LOST and FOUND reports with a report-type
  selector and displays up to three teal report cards per row; scroll down for
  additional rows. Returned history contains only reports whose status is
  Returned.
- Item cards show report details on the left and the item photo on the right;
  select a card to expand its full details.
- Add and edit reports in a modal form while preserving existing report
  validation, matching suggestions, and persistence behavior.
- Move resolved items to returned history, or deleted reports to deleted history.
- Use **Undo** to reverse the latest record edit, status change, or deletion.
- **Clear history** permanently clears returned and deleted records after
  administrator password confirmation.

Records in the active, returned, and deleted stacks are saved to
`unilost_data.csv` when the application closes and reloaded on the next launch.
The application locates its folder from the running class files, so the CSV
and `unilost_images` folder stay beside the application assets regardless of
the terminal's current directory. Keep the CSV file and `unilost_images`
folder together with the application when moving its data to another computer.

The UniLost branding image is loaded from `assets\unilost-logo.png`. The login
banner at `assets\login-team.jpg` is optional.
