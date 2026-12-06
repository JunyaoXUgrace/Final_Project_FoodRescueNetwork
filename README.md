# Food Rescue Network

Food Rescue Network is an INFO 5100 Java Swing project that helps Boston donors, food banks, volunteer drivers, and public health staff coordinate surplus food donations. A donor can publish a listing, a driver can deliver it, and food bank staff can trace the same donation through receipt and distribution. Shared records help each organization see what happened at the previous step and who acts next.

## Run the application in NetBeans

1. Use JDK 17 or later. In NetBeans, choose **File → Open Project** and open the inner **FoodRescueNetwork** folder that contains `build.xml` and `nbproject/`. The project includes Java Faker and its dependencies in `lib/`.
2. To try the shared demo, open **Project Properties → Run → VM Options**. The project is configured with `-Dfoodrescue.store=data/shared-demo-02.frn`. If that file already exists on your computer, use a new filename such as `-Dfoodrescue.store=data/shared-demo-03.frn`.
3. Select **Clean and Build**, then **Run Project**. On a fresh store, each demo account starts with its username as its password. For example, enter `bank.coordinator` in both fields. See [Demo login accounts](#demo-login-accounts) for the full list.
4. Use **Sign out** to switch roles within the same session. Close the application window to save. Reusing the same filename resumes that local session. An unused filename starts a fresh demo and preserves your earlier work.

## Team contributions and responsibilities

The Boston network has four enterprises, eight operational organizations, and ten operational roles. The System Admin and Enterprise Admin roles are additional.

| Team member | Enterprise | Contributions and responsibilities |
| --- | --- | --- |
| Eda Imer | Food Donor | Donor applications, food listing management, pickup readiness, and the Donor Manager’s monthly report. Owns the reusable Enterprise Admin work area for managing organizations and accounts. |
| Junyao Xu | Food Bank | Built the shared NetBeans foundation, shared demo data, and Shared Work Queue updates. Developed the three Food Bank work areas for claims, pickup requests, receipts, inventory, distribution, and waste tracking. |
| Neelaveni Ambati | Volunteer Logistics | Driver management, pickup assignment, delivery updates, and failure reporting. Owns the System Admin work area for networks, enterprises, and enterprise-admin accounts. |
| Sonal Gabburi | City Health Department | Donor approval decisions, inspection results, and listing-specific safety alerts. Owns the Compliance Officer workflow for resolving alerts and maintaining prohibited food categories. |

## Shared demo data

A fresh session contains **25 food listings, 12 pickup requests, 5 inventory batches, and 7 distribution requests**. Of the 25 listings, 7 are available, 3 are claimed and awaiting preparation, and 15 are marked ready for pickup. The demo also includes donor approval, inspection, and safety alert records.

Java Faker generates display names, name suffixes for two Food Bank organizations, donation weights, and community program names. Food names, categories, distribution quantities, decision notes, and workflow steps are predefined so teammates can repeat the same scenarios.

## Follow a pickup across roles

1. Sign in as `dispatcher` and assign the **Brown Rice** pickup to the demo driver.
2. Sign in as `driver`, open the assigned trip, and mark it picked up and then delivered.
3. Sign in as `inventory.staff`, open **Deliveries**, and confirm receipt. This creates the inventory batch. Delivery and receipt are separate steps.
4. Sign in as `bank.coordinator` and open **Work queue → Sent**. Search for **Brown Rice**, select its **Pickup** request, and click **View details** to check the status, pounds, and receipt confirmation. **Back** returns to the list.

To see a failed pickup, search the same queue for **Cornmeal**. Its details show the driver’s recorded reason for the failure.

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

The Donor Manager can generate a monthly listing report. The proposal also calls for a network-wide summary of pounds donated at confirmed receipt, delivered, distributed, and recorded as waste, plus the number of completed pickups. This version defines those measures in `ReportingService`. The network-wide report screen is still pending.

To run the regression suite, select **Run → Test Project** in NetBeans. With Apache Ant installed, you can also run `ant clean jar test` from the inner `FoodRescueNetwork/` folder. The suite uses separate test data and covers login and permissions, request routing, food safety, inventory reservations and deductions, and saving and reopening a session.

## Demo login accounts

These 15 accounts are available in a fresh demo session. If you changed a password in a saved session, use the updated password when you reopen that session.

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