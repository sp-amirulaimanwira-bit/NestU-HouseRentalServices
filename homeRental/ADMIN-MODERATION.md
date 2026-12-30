# NestU Module 4 – Administration and Moderation

**Owner:** Muhammad Hariz Iskandar bin Othman (SX231693ECJHF01)

The administrator keeps the platform reliable. Administrators can:

- **Review listings:** approve or reject each pending listing, with a reason for rejection.
- **Handle reported listings:** dismiss a report, request a correction, or deactivate the listing.
- **Manage user accounts:** suspend and reactivate accounts.
- **View reports:** listings, users, student reports and rental requests by status, with a CSV export.
- **Check the activity log:** every action, filtered by date.

Administrators **do not** accept or reject rental requests (that is the owner's decision in Module 3), and they do not handle payments.

## Run in the VS Code PowerShell terminal

From the repository root, with Java 17 or later installed:

```powershell
cd homeRental
$env:NESTU_TEST_PASSWORD = 'test123'
.\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=test-login,search-demo,admin-demo'
```

Open <http://localhost:8080/login> and sign in with the password you set:

| Account | Role | Goes to |
|---|---|---|
| `admin1` | Administrator | <http://localhost:8080/admin> |
| `owner1` | Property owner | <http://localhost:8080/owner/listings> |
| `student1` | Student | Home page / Browse Homes |

Run the tests with `.\mvnw.cmd test` from `homeRental`.

These profiles use an in-memory H2 database, so the demo data is recreated every time the app starts.
If port 8080 is busy on your PC, set another port first, e.g. `$env:SERVER_PORT = '8082'`.

The profiles do the following:

- `test-login` gives the three test accounts.
- `search-demo` adds sample listings in every status.
- `admin-demo` adds sample user accounts and three open student reports.

## Pages (Spring MVC)

| URL | Method | Controller method | View | What it does |
|---|---|---|---|---|
| `/admin` | GET | `AdminController.dashboard` | `admin/dashboard` | Summary cards, listings waiting for review, recent activity |
| `/admin/listings?status=` | GET | `listings` | `admin/listings` | Review queue (Pending by default), filter by status |
| `/admin/listings/{id}` | GET | `listing` | `admin/listing-detail` | Full listing details, approve/reject form, open reports, history |
| `/admin/listings/{id}/approve` | POST | `approve` | redirect | `PENDING` → `APPROVED` (or `FULLY_BOOKED` if 0 units) |
| `/admin/listings/{id}/reject` | POST | `reject` | redirect | `PENDING` → `REJECTED`, reason required, owner notified |
| `/admin/reported` | GET | `reported` | `admin/reported` | Open student reports and recently handled reports |
| `/admin/reported/{id}` | POST | `resolve` | redirect | Dismiss / request correction / deactivate |
| `/admin/users?role=&status=` | GET | `users` | `admin/users` | User list with filters |
| `/admin/users/{u}/suspend` | POST | `suspend` | redirect | Suspend a student or owner (reason required) |
| `/admin/users/{u}/reactivate` | POST | `reactivate` | redirect | Reactivate a suspended account |
| `/admin/summary` | GET | `summary` | `admin/summary` | Reports with bar charts |
| `/admin/summary/listings.csv` | GET | `exportListings` | CSV file | Export for Excel |
| `/admin/log?from=&to=` | GET | `moderationLog` | `admin/log` | Moderation log with date filter |
| `/listings/{id}/report` | GET/POST | `ReportListingController` | `moderation/report-form`, `report-done` | Student reports a listing (from the details page) |
| `/notifications` | GET | `NotificationController` | `moderation/notifications` | A user reads messages from the admin |

All business rules are in `AdminService`. The controllers only read input, call the service and choose a view.

## Business rules

- Only **pending** listings can be approved or rejected. Approving a listing with 0 units makes it Fully booked.
- Rejecting a listing, suspending an account, and hiding a reported listing all need a **reason of 10–500 characters**.
- If the owner edited the listing while the admin was reviewing it, the decision is refused (version check).
- Students can only report approved or fully booked listings, and only once while their report is open. Owners cannot report their own listing. Choosing "Other" needs a description.
- Hiding or deactivating a reported listing closes **every** open report on that listing.
- Admins cannot suspend their own account or another administrator.
- A suspended user is signed out on their next request and sees a "suspended" message on the login page.
- Every action is written to `moderation_log`. The affected owner or user gets a notification.

## Database tables (Module 4)

| Table | Key | Main columns | Relationship |
|---|---|---|---|
| `managed_accounts` | `username` (PK) | role, status (ACTIVE/SUSPENDED), status_reason, joined_at, status_changed_at, version | `username` = login name; also the `owner_key` of `property_listings` |
| `listing_reports` | `id` (PK) | listing_id (FK), reporter_key, reason, details, status (OPEN/DISMISSED/ACTION_TAKEN), created_at, resolved_by, resolution_note, resolved_at | many reports → one `property_listings` row |
| `moderation_log` | `id` (PK) | admin_key, action, target_type (LISTING/ACCOUNT/REPORT), target_id, target_label, reason, created_at | points to the listing, account or report it changed |
| `notifications` | `id` (PK) | recipient_key, message, created_at | `recipient_key` = login name of the user |

Module 4 reads and updates `property_listings` (Module 1) only through the entity's own `approve()`, `reject()` and `deactivate()` methods.

## Team integration

- **Module 1 (listings):** new or edited listings arrive in the review queue as `PENDING`. Approved listings appear in search.
- **Module 2 (search):** the "Report this listing" button on the details page now opens `/listings/{id}/report` (students only).
- **Module 3 (accounts and requests):**
  - When the real login replaces `test-login`, give administrators `ROLE_ADMIN`. Accounts are added to `managed_accounts` automatically the first time they sign in, or Module 3 can call `AdminService.registerIfNew(username, role)` at registration.
  - To show rental requests in the admin reports, add a bean that implements `RentalRequestStats`. The admin can only view these numbers.
  - The `notifications` table can be reused for request updates.
- **Security:** Module 4's chains use orders 20–22 and only match `/admin/**`, `/listings/*/report` and `/notifications`.
