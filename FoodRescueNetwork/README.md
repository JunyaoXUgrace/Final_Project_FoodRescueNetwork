# Food Rescue Network · Shared Base

Shared NetBeans project for the INFO 5100 team. All four enterprises use the same Boston ecosystem during a session. The first pull request gives each member a working login, an enterprise-specific place to add screens, and shared request and record types.

## Open and run

1. Unzip the archive. In NetBeans, choose **File → Open Project** and select the **FoodRescueNetwork** folder containing `build.xml` and `nbproject/`.
2. Use a JDK supporting Java 17 or later. If NetBeans asks for a platform, select it in **Project Properties → Libraries → Java Platform**.
3. Right-click the project and select **Clean and Build**, then **Run**. The main class is `foodrescue.ui.MainJFrame`. This Java SE Ant project builds offline. Its five Java Faker JARs are included under `lib/` and referenced by relative paths.
4. On the first run, enter the same username in both the **Username** and **Password** fields. For example, use `bank.coordinator` for both. This applies to all 15 demo accounts, including administrators. Type the password in lowercase and include any dots. Use **Sign out** to try another role. The first launch prepares these demo accounts in the background. Later launches load the saved ecosystem.

With Ant on the command line, run `ant clean jar` and then `java -jar dist/FoodRescueNetwork.jar` from this folder. Keep `dist/lib/` beside the built JAR.

## Run the PR checks

Choose **Run → Test Project** in NetBeans with FoodRescueNetwork selected, or run this command from the project folder with Ant:

```sh
ant clean jar test
```

The **Test Packages** source root contains `foodrescue.regression.SharedBaseRegression` and its focused checks. `ant regression` runs the same suite on its own. Each run uses fresh, local fixtures. A successful run prints ten `PASS` lines. Six regression groups check the hierarchy, login, starter handoffs, donor editing, dispatch and stock. The other four groups check the bundled Faker libraries, admin CRUD, profile/password/time validation, and save/load. An assertion failure stops the build with a nonzero exit code. Tests use their own fixtures and temporary storage.

## Local session storage

Run one application per save file. The default is `data/ecosystem.frn` under the working directory (the project folder for NetBeans Run). Closing the application **window** saves all enterprises together, then exits. **Sign out** switches users in memory. The IDE’s Stop action or a force quit can interrupt a session before the close handler runs. The local data directory is ignored by Git. For an independent test session, pass a different JVM property, for example:

```sh
java -Dfoodrescue.store=data/demo-2.frn -jar dist/FoodRescueNetwork.jar
```

A missing file initializes the Boston fixture. A corrupt or incompatible file produces an error and stays on disk for recovery. A save failure keeps the current session open so you can retry. The file store writes a versioned Java object graph to a temporary file, verifies it can be loaded, and atomically replaces the prior snapshot. This preserves shared references and the unique-ID counter. Use application-generated local snapshots for this single-process desktop project.

**After syncing a teammate’s changes**, keep using your local snapshot during normal development. If a model change makes it unreadable, or if you want the revised seed data, close the app and move the current snapshot to a backup location. When no file exists at `data/ecosystem.frn` (or your configured save path), the next launch builds a fresh Boston fixture. Keep the backup for any test records you want to retain. An existing snapshot keeps its saved passwords. To try the username-based demo logins alongside that snapshot, start with a different, unused save path as shown above.

## Development entry points

- **Admin screens.** Use `AdministrationService` for scoped lists, creation, renaming, removal, user profile/status updates and password resets. Neelaveni’s System Admin manages networks, enterprises and enterprise-admin accounts. Eda’s Enterprise Admin manages operational organizations and accounts within its own enterprise. Use the existing typed enterprise/organization constructors. Hard deletion checks business history and dependent records. Deactivate an account with retained history. Admins can open their scoped account directory from the shared navigation.
- **User input.** `UserProfile(name, email, phone)` stores a name and optional contact details. `UserProfile.named(name)` supports the name-only account API. `FieldValidation` validates supplied contacts. The driver profile’s phone is the required dispatch contact. `PasswordPolicy.validate(char[])` applies when an administrator creates an account or resets a password. It accepts passphrases of 12 or more characters, including spaces, and rejects control characters, whitespace-only strings and single-character repetition. Password changes produce a new salt. Authentication retains PBKDF2-HMAC-SHA512 with 210,000 iterations, a 16-byte random salt and a 256-bit result.
- **Shared UI and time.** Use `Dialogs.error` or `Dialogs.warning` on Swing’s event thread. Use `BostonTime.toInstant` for form input, `toLocal` for display and `formatQueueTime` in tables. Spring-forward gaps are invalid. A repeated fall time can be supplied with an explicit UTC offset.
- **Faker.** `FakerChecks` uses a seeded real Faker to generate a name and a regex-based code. Sources, versions, checksums and notices are in `lib/THIRD-PARTY.md`. Shared modules with no assigned individual owner are marked **Shared Component — Ownership TBD**.

## Demo accounts and team entry points

Each role has a blank NetBeans JPanel Form named `…WorkAreaJPanel` in its UI package. The left side of `MainJPanel` contains the login and session controls. After login, the right side opens the signed-in role’s form using a CardLayout. The shared navigation provides **Work queue** for operational roles and **Account directory** for administrators. Each enterprise also has an Admin organization outside the eight operational organizations.

| Enterprise / member | Organization | Role and username | UI package |
| --- | --- | --- | --- |
| Food Donor · Eda | Donor Management | Donor Manager · `donor.manager` | `foodrescue.ui.donor` |
| Food Donor · Eda | Food Preparation | Preparation Staff · `prep.staff` | `foodrescue.ui.donor` |
| Food Bank · Junyao | Food Intake | Food Bank Coordinator · `bank.coordinator` | `foodrescue.ui.bank` |
| Food Bank · Junyao | Food Intake | Inventory Staff · `inventory.staff` | `foodrescue.ui.bank` |
| Food Bank · Junyao | Community Distribution | Distribution Staff · `distribution.staff` | `foodrescue.ui.bank` |
| Volunteer Logistics · Neelaveni | Dispatch | Dispatcher · `dispatcher` | `foodrescue.ui.logistics` |
| Volunteer Logistics · Neelaveni | Delivery | Driver · `driver` | `foodrescue.ui.logistics` |
| City Health Department · Sonal | Donor Approval | Approval Officer · `approval.officer` | `foodrescue.ui.health` |
| City Health Department · Sonal | Safety & Inspection | Inspector · `inspector` | `foodrescue.ui.health` |
| City Health Department · Sonal | Safety & Inspection | Compliance Officer · `compliance.officer` | `foodrescue.ui.health` |

The System Admin login is `system.admin`. The four Enterprise Admin logins are `donor.admin`, `bank.admin`, `logistics.admin`, and `health.admin`. Their work areas are in `foodrescue.ui.admin`. System Admin sees the ecosystem account directory. Enterprise Admin sees only accounts belonging to that enterprise. The proposal assigns System Admin CRUD to Neelaveni and the reusable Enterprise Admin CRUD screen to Eda.

## Follow two requests through the queues

The fixture in `config/StarterScenario.java` uses the fictional Harbor Street Bakery applicant.

1. Sign in as `donor.manager`. Open **Work queue → Sent** and note the Donor Approval request ID and record ID.
2. Sign out and sign in as `approval.officer`. **Work queue → Inbox** contains that request, marked **Pending**. Switch to **Sent** to see an **Inspection** request against the same donor record.
3. Sign in as `inspector`. Find that Inspection request in **Inbox**, marked **Requested**. Then try `compliance.officer`. Its inbox is empty even though both roles belong to Safety & Inspection.
4. For Food Bank, try `bank.coordinator` to open Junyao's coordinator panel. Try `bank.admin` to see the four Food Bank accounts under **Account directory**. The starter scenario ends before food is listed or claimed.

## Shared contracts

| Type | Sender → receiving role | Status path |
| --- | --- | --- |
| `DonorApprovalRequest` | Donor Manager → Approval Officer | Pending → Approved or Rejected |
| `ClaimRequest` | Food Bank Coordinator → Donor Manager | Confirmed on creation |
| `PickupRequest` | Food Bank Coordinator → Dispatcher → assigned Driver | Requested → Assigned → Picked Up → Delivered. An assigned or picked-up trip can fail with a reason. |
| `DistributionRequest` | Distribution Staff → Inventory Staff | Pending → Approved or Rejected. Approved → Completed consumes the reservation. Approved → Rejected releases it. |
| `InspectionRequest` | Approval Officer → Inspector | Requested → Completed |
| `SafetyAlert` | Inspector → Compliance Officer | Open → Resolved |

- `foodrescue.model` holds the hierarchy, account directory and concrete role classes. Generate IDs with `system.nextId(prefix)`. Each work area receives the original `EcoSystem` and the signed-in `UserAccount`. Sign-out removes the previous work area.
- `foodrescue.model.domain` defines `DonorProfile`, `FoodListing`, `InventoryBatch`, `WasteRecord`, `DriverProfile` and `SafetyPolicy`. Read records from their owning enterprise. Pounds use `BigDecimal`. Expiry and request timestamps use `Instant`. The queue displays Boston local time.
- `foodrescue.model.work` defines the six typed requests, their status changes and `WorkQueue`. After validating a new action in the relevant enterprise service, call `new WorkRoutingService(system).submit(request)`. The sender history and the receiving organization hold the same request object. Dispatch assigns through `LogisticsService.assignDriver`. The Delivery organization and the assigned driver’s personal inbox receive the same pickup object. The coordinator and dispatcher keep their references. Other drivers only see their own assignments.
- `foodrescue.service` contains the four enterprise services below, authentication, queue routing, scoped admin CRUD and the report contract. Account creation validates role, organization, global username uniqueness, profile and password. Each account stores a fresh salt and a PBKDF2-HMAC-SHA512 hash.
- `foodrescue.config` creates the demo accounts, organizations, and two requests. Extend this module with the required Java Faker fixtures and invalid-action scenarios in the next milestone.
- `foodrescue.persistence.FileEcoSystemStore` implements the shared save/load interface. `foodrescue.service.ReportingService` defines the five outputs for the later reporting milestone.

## Enterprise service boundaries

Pass the **same** `EcoSystem` and signed-in `UserAccount` from the work area to its service. Fetch the existing listing, batch or request from its enterprise directory or queue. Each action works with that object and checks its scope. Model methods maintain record invariants. A JPanel calls the service for business actions.

| Primary owner | Entry points implemented in this base | Next work on the member branch |
| --- | --- | --- |
| Eda Imer · Food Donor | `DonationService.editListing` and `withdrawListing` accept the owning Donor Manager. An available listing can change name, category, pounds and future expiry in one edit. Its ID and donor stay fixed. | Application and listing forms, approved-donor publication, preparation updates, the reusable Enterprise Admin CRUD screen. |
| Junyao Xu · Food Bank | `FoodBankService.confirmReceipt`, `reserve`, `release` and `deduct` check the signed-in staff role, original request and live stock. | Browse and whole-listing claim actions, program request entry, inventory and waste screens, feedback and cross-enterprise integration. |
| Neelaveni Ambati · Volunteer Logistics | `LogisticsService.assignDriver` validates the dispatcher, registered driver, ready listing and current safety. One driver can have one active trip. | Driver management, dispatcher and driver panels, authorized trip updates, failure handling and the System Admin CRUD screen. |
| Sonal Gabburi · City Health | `SafetyService.isUsable(network, listing, at)` checks the published record, expiry, blocked flag and current prohibited categories. | Approval decisions, inspections, opening and resolving alerts, policy maintenance and screens. |

**Inventory contract.** Only a confirmed, delivered pickup creates a live batch. `getReceivedLbs()` records the whole listing at receipt. `getRemainingLbs()` reports received pounds less completed distributions and recorded waste, `getReservedLbs()` totals approved reservations, and `getAvailableLbs()` is remaining minus reserved. Approval reserves pounds on that specific request. Rejection releases its reservation. Completion consumes the approved pounds once. A repeated receipt or deduction fails without changing stock. Safety holds can prevent a handoff while physical stock remains on hand. Report completed distributions and actual discards separately.

**Shared work.** Coordinate request identities, sender/receiver roles and state names with the teams using them. Comments in the request and service classes name those dependencies. The proposal leaves the individual owners of Faker, persistence and reporting open. Faker scenarios, report calculations and business screens belong to later PRs.

## Add a feature on your branch

In **Source Packages**, open the work area for your role and select **Design**. For example, the Food Bank coordinator form is `foodrescue.ui.bank.FoodBankCoordinatorWorkAreaJPanel`. Its canvas starts empty. You can drag components from the Palette or create additional panels when your feature needs them.

All UI pages are GUI Builder forms. The login page is `MainJPanel`, the shared views are `QueueJPanel` and `DirectoryJPanel`, and the application window is `MainJFrame`. NetBeans keeps each visual form in a `.form` file next to its matching `.java` source. Include both when sharing a form change. At runtime, the work area receives the signed-in account and shared ecosystem. Login, logout, the work queue and the account directory are handled outside the editable form.

## First pull request

1. In the local clone of `Final_Project_FoodRescueNetwork`, switch to `junyao` and sync it with the current `main`. Copy this entire `FoodRescueNetwork/` folder into the repository root, alongside the existing proposal and diagrams.
2. Stage the folder with `git add FoodRescueNetwork/` and review `git diff --cached --stat`. A suitable commit and PR title is **Add shared NetBeans base for Food Rescue Network**.
3. Push `junyao` and open the PR with **base `main`** and **compare `junyao`**. Include the result of `ant clean jar test` and the two-account queue check in the PR description.
4. After the merge, each member switches to their existing branch (`eda`, `junyao`, `neelaveni`, or `sonal`), runs `git fetch origin` and `git merge origin/main`, and continues on that branch. Commit the extracted project files. The course asks for the complete project folder at final submission.

## Course sources

- **Assignment PDF, pp. 2–5.** The four-person criteria specify one ecosystem, one network, four enterprises, eight organizations, ten operational roles and at least six work-request types. The final deliverable includes admin CRUD, Faker data, reporting and the complete uncompressed project folder.
- **Approved proposal, pp. 3–10 and 12–13.** The role table, Boston hierarchy, UML, six request paths, workflow rules and implementation plan define the team boundaries and shared contracts.
- **Canvas “Submission Information” screenshot, items 1–3.** Use a private repository, a main branch and a branch per member. Merge contributions through pull requests. Item 3 specifies a **minimum of 50 commits for the group project**, with appropriate messages, pushed before the deadline.
