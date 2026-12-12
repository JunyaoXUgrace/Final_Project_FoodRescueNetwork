# Food Rescue Network
Food Rescue Network is an INFO 5100 Java Swing project that helps Boston donors, food banks, volunteer drivers, and public health staff coordinate surplus food donations. A donor can publish a listing, a driver can deliver it, and food bank staff can trace the same donation through receipt and distribution. Shared records help each organization see what happened at the previous step and who acts next.


## Run the application in NetBeans
1. Use JDK 17 or later. In NetBeans, choose **File → Open Project** and open the inner **FoodRescueNetwork** folder that contains `build.xml` and `nbproject/`. The project includes Java Faker and its dependencies in `lib/`.
2. To try the shared demo, open **Project Properties → Run → VM Options**. The project is configured with `-Dfoodrescue.store=data/shared-demo-02.frn`. If that file already exists on your computer, use a new filename such as `-Dfoodrescue.store=data/shared-demo-03.frn`.
3. Select **Clean and Build**, then **Run Project**. On a fresh store, each demo account starts with its username as its password. For example, enter `bank.coordinator` in both fields. See [Demo login accounts](#demo-login-accounts) for the full list. An internet connection is needed only for the map views.
4. Use **Sign out** to switch roles within the same session. Close the application window to save. Reusing the same filename resumes that local session. An unused filename starts a fresh demo and preserves your earlier work.


## Team contributions and responsibilities
The Boston network has four enterprises, eight operational organizations, and ten operational roles. The System Admin and Enterprise Admin roles are additional.


| Team member | Enterprise | Contributions and responsibilities |
| --- | --- | --- |
| Eda Imer | Food Donor | Developed the Donor Manager and Preparation Staff work areas, including donor approval applications, food listing creation, editing and withdrawal, multi-criteria search functionality, pickup details, pickup readiness management, and monthly reporting for both roles. Implemented the Food Donor business logic in DonationService, including donor approval eligibility, listing ownership validation, duplicate application prevention, food listing status transitions, and safety restrictions that prevent blocked donations from progressing through the workflow. Developed regression tests to verify donation operations, validation rules, and cross-enterprise workflow behavior. Designed and implemented the reusable profile management dialog, including contact information updates, password changes, and field validation, which is shared across multiple roles. Developed the shared Enterprise Admin work area across all four enterprises, including organization creation, renaming and deletion, user account management, password resets, account activation and deactivation, role assignment, and enterprise-scoped permissions. Redesigned the Donor Manager, Preparation Staff, and Enterprise Admin dashboards using the shared Soft Sage theme, implementing responsive layouts, expandable tables, improved component alignment, and readable expiration date formatting. Designed the Food Rescue Network Boston logo and integrated the application branding into the shared login screen and session sidebar. Contributed to cross-enterprise integration testing, peer code reviews, regression testing, and the development and design of the final project presentation. | 
| Junyao Xu | Food Bank | Built the shared NetBeans project foundation, including the ecosystem hierarchy, shared models and services, role-based authentication, work request routing, GUI Builder forms, and data persistence. Developed the Food Bank Coordinator, Inventory Staff, and Distribution Staff work areas for donation search and claiming, pickup requests and tracking, receipt confirmation, inventory management, distribution approvals, stock reservations and deductions, and waste tracking. Implemented business logic and workflow validation in FoodBankService and wrote inventory regression tests. Enhanced the Shared Work Queue with search, filtering, sorting, and details for all six request types. Integrated Java Faker and created shared demo data for cross-role and cross-enterprise testing. Improved sign-in feedback for deactivated accounts. |
| Neelaveni Ambati | Volunteer Logistics | Developed the Dispatcher and Driver work areas, including driver records, driver assignment to ready pickups, trip updates (Picked Up, Delivered), and failure reporting with a reason. Implemented LogisticsService, including the one-active-trip rule per driver and the readiness and safety checks before assignment. Developed the System Admin work area for networks, enterprises, donor pickup addresses, and enterprise-admin accounts, with validation that applies an enterprise's name and address together or not at all. Implemented the system-wide reporting dashboard (NetworkReportingService), which counts each transaction once, and the pickup-address snapshot so completed trips keep the original address. Wrote the logistics, reporting, and admin regression tests. | 
| Sonal Gabburi | City Health Department | Developed the Approval Officer, Inspector, and Compliance Officer work areas. Built the Approval Officer screen for approving or rejecting donor applications with a decision reason and requesting donor inspections, with a follow-up rule so a donor who fails an inspection can't be approved until a follow-up inspection passes. Built the Inspector screen for recording Pass/Fail inspection results with notes and issuing listing-specific safety alerts that block food across the Food Bank and Volunteer Logistics enterprises. Built the Compliance Officer screen for releasing or rejecting safety alerts (expired food can never be released, and rejected food stays blocked and can’t be alerted again) and for adding, renaming, and removing prohibited food categories, which immediately make matching listings unusable network-wide. Implemented the City Health business logic and role, inbox, and status validation in SafetyService. Made all three City Health tables store the record object in column 0 and read it through the table model, so row selection works with arrow keys and with dragged column headers. Designed and built the team's advanced feature: in-app maps and item tracking. View on map shows an address on a real OpenStreetMap street map inside the app, and Track item follows one food item from donor to food bank, with progress steps, a live route map with a moving truck, City Health holds, the donor's inspection status, and the item's history. Added these buttons to work areas in all four enterprises and wrote MapFeatureChecks to test every button on every screen. |


## Shared demo data
A fresh session contains **25 food listings, 12 pickup requests, 5 inventory batches, and 7 distribution requests**. Of the 25 listings, 7 are available, 3 are claimed and awaiting preparation, and 15 are marked ready for pickup. The demo also includes donor approval, inspection, and safety alert records.


Java Faker generates display names, name suffixes for two Food Bank organizations, donation weights, and community program names. Food names, categories, distribution quantities, decision notes, and workflow steps are predefined so teammates can repeat the same scenarios.


## Follow a pickup across roles
1. Sign in as `dispatcher` and assign the **Brown Rice** pickup to the demo driver.
2. Sign in as `driver`, open the assigned trip, and mark it picked up and then delivered.
3. Sign in as `inventory.staff`, open **Deliveries**, and confirm receipt. This creates the inventory batch. Delivery and receipt are separate steps.
4. Sign in as `bank.coordinator` and open **Work queue → Sent**. Search for **Brown Rice**, select its **Pickup** request, and click **View details** to check the status, pounds, and receipt confirmation. **Back** returns to the list.


To see a failed pickup, search the same queue for **Cornmeal**. Its details show the driver’s recorded reason for the failure.


## Follow a safety alert across roles
1. Sign in as `inspector`. **Inspection requests** shows a follow-up inspection for Harbor Street Bakery. Select it, choose **Pass** or **Fail**, add notes, and click **Record result**. **Food listings** shows **Canned Beans** with Blocked **Yes**, because it has an open safety alert.
2. Sign in as `distribution.staff` or `inventory.staff`. The Canned Beans distribution request can't be completed while the safety hold is active.
3. Sign in as `compliance.officer`. Select the Canned Beans alert, enter a resolution note, and click **Release food** to lift the hold, or **Reject food** to keep it blocked permanently. Expired food can't be released.
4. Still as `compliance.officer`, add a category such as `Produce` under **Manage prohibited category**. Every Produce listing becomes unusable right away. For example, `bank.coordinator` can no longer claim Carrots. Remove the category to undo it.


A donor whose most recent inspection failed can't be approved until a follow-up inspection passes. Reject is always available.


## Advanced feature: in-app maps and Track item
**View on map** opens an address on a real street map (OpenStreetMap) inside the app. Drag to move, scroll to zoom, **Reset view** to go back, and **Open in Google Maps** for directions.


**Track item** follows one food item from donor to food bank in a single popup:
- **Progress steps:** Listed → Claimed → Driver assigned → Picked up → Delivered
- **Live map:** depot, donor, and food bank pins, a driving route along real roads, and a truck that moves with the pickup status
- **City Health hold:** a red "Held by City Health" tag on the donor pin when the item has a safety alert
- **Donor safety:** the donor's approval status and latest inspection result
- **Item history:** every step for that item, in order. The popup refreshes every 3 seconds.


| Work area | View on map | Track item |
| --- | --- | --- |
| Donor Manager | | ✓ |
| Food Listing Details, Pickup Request Details | ✓ | ✓ |
| Dispatcher, Driver | ✓ | ✓ |
| Approval Officer | ✓ | |
| Inspector | ✓ | ✓ |
| Compliance Officer | | ✓ |


**Try it:** sign in as `dispatcher` and assign **White Rice** to the driver, then sign in as `inspector`, select White Rice, and click **Track item**. The truck drives toward the donor. Mark it picked up and delivered as `driver` to watch it move to the food bank.


**Notes:** Maps need an internet connection; without one, the popup still shows the steps and history. Addresses are looked up with OpenStreetMap Nominatim and routes come from OSRM, with no API key needed. The donor pin uses the donor's saved address. The food bank and depot pins are approximate because those enterprises don't store an address. The truck shows trip progress from the pickup status; it isn't live GPS. Map data © OpenStreetMap contributors.




## Work requests
The Shared Work Queue has **Inbox** and **Sent** views for operational roles. Users can search, filter by type or status, sort, and open the details of requests visible to their role.
| Request | Handoff | What it records |
| --- | --- | --- |
| Donor Approval | Donor Manager → Approval Officer | Application and approval decision |
| Food Claim | Food Bank Coordinator → Donor Manager | Confirmation that the food bank claimed the entire listing |
| Pickup | Food Bank Coordinator → Dispatcher → Driver | Assignment, pickup, delivery, or failure |
| Distribution | Distribution Staff → Inventory Staff | Inventory Staff approves or rejects the requested pounds. Distribution Staff confirms distribution of approved stock. |
| Inspection | Approval Officer → Inspector | Inspection result and notes |
| Safety Alert | Inspector → Compliance Officer | A safety concern about a specific listing and the decision to release or reject the food |


## Architecture, reporting, and tests
Swing work areas share one `EcoSystem`. The model links enterprises, organizations, users, food records, and requests. Services enforce role permissions and business rules. Credentials use salted password hashes, and local persistence saves the ecosystem across sessions.


**Reporting.** The Donor Manager and Preparation Staff each have a monthly report. The System Admin work area has a **System Report** tab with the network-wide summary: pounds donated (counted when the food bank confirms receipt), delivered, distributed, and recorded as waste, plus the number of completed pickups, a pickup-status breakdown, and per-food-bank totals. `NetworkReportingService` calculates the figures from the underlying records, so each transaction is counted once. **Refresh Report** updates the timestamp without changing the totals.


**Tests.** To run the regression suite, select **Run → Test Project** in NetBeans. With Apache Ant installed, you can also run `ant clean jar test` from the inner `FoodRescueNetwork/` folder. The suite uses separate test data and prints a `PASS` line for each group. The groups cover login and permissions, request routing, food safety, inventory reservations and deductions, the system report, admin CRUD, the donor name staying in step with its enterprise, duplicate, blocked, and expired claims, distribution requests above the available pounds, and saving and reopening a session.
The advanced feature has its own test, test/foodrescue/ui/MapFeatureChecks.java. Right-click it and choose Run File. It runs offline with stand-in maps and checks every tracker state and every View on map and Track item button on every screen. It opens and closes popups while it runs. Test Project runs only the regression suite, so run this file separately. 


## Demo login accounts
These 15 accounts are available in a fresh demo session. If you changed a password in a saved session, use the updated password when you reopen that session.
Demo passwords match their corresponding usernames for easy sign-in and quick role switching during testing and demonstrations. These initial passwords are intended for demo purposes only. For actual use, users should change their passwords after signing in. All passwords created or reset by an administrator must comply with the password policy of at least 12 characters.
| Enterprise or scope | Role | Username | Initial password |
| --- | --- | --- | --- |
| Food Donor | Donor Manager | `donor.manager` | `donor.manager` |
| Food Donor | Preparation Staff | `prep.staff` | `prep.staff` |
| Food Bank | Food Bank Coordinator | `bank.coordinator` | `bank.coordinator` |
| Food Bank | Inventory Staff | `inventory.staff` | `inventory.staff` |
| Food Bank | Distribution Staff | `distribution.staff` | `distribution.staff` |
| Volunteer Logistics | Dispatcher | `dispatcher` | `dispatcher` |
| Volunteer Logistics | Driver | `driver` | `driver` |
| City Health Department | Approval Officer | `approval.officer` | `approval.officer` |
| City Health Department | Inspector | `inspector` | `inspector` |
| City Health Department | Compliance Officer | `compliance.officer` | `compliance.officer` |
| Food Donor | Enterprise Admin | `donor.admin` | `donor.admin` |
| Food Bank | Enterprise Admin | `bank.admin` | `bank.admin` |
| Volunteer Logistics | Enterprise Admin | `logistics.admin` | `logistics.admin` |
| City Health Department | Enterprise Admin | `health.admin` | `health.admin` |
| Ecosystem | System Admin | `system.admin` | `system.admin` |
