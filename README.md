# NestU Home Rental

NestU is a student rental demo for the UTM Skudai area. Property owners submit listings, administrators review them, and students browse published rentals and report problems.

## 1. Run the system

1. Install a JDK (Java 17 or later) and check it with `java -version`.
2. Extract `homeRental.zip`. Open a terminal in the extracted `homeRental` folder that contains `pom.xml`, `mvnw`, and `mvnw.cmd`.
3. Set a password for the local demo accounts, then start the app.

**Windows PowerShell**

```powershell
$env:NESTU_TEST_PASSWORD = 'choose-a-local-password'
.\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=test-login,search-demo,admin-demo'
```

**macOS or Linux**

```bash
export NESTU_TEST_PASSWORD='choose-a-local-password'
sh ./mvnw spring-boot:run '-Dspring-boot.run.profiles=test-login,search-demo,admin-demo'
```

Replace `choose-a-local-password` with your own demo password. Keep the terminal open while using the app and press **Ctrl+C** to stop it. The first run needs access to Maven Central to download Maven and the project dependencies. The demo uses an in-memory H2 database and loads sample listings, accounts, and reports at startup. Restarting clears your changes and reloads the sample data.

If port 8080 is already in use, set `$env:SERVER_PORT = '8082'` in PowerShell or `export SERVER_PORT=8082` in Bash before starting the app. Use port 8082 in the links below.

## 2. Open the system

| Page | Local link | Access |
| --- | --- | --- |
| Home | [http://localhost:8080/](http://localhost:8080/) | Public |
| Browse Homes | [http://localhost:8080/listings](http://localhost:8080/listings) | Public |
| Log In | [http://localhost:8080/login](http://localhost:8080/login) | Demo accounts |
| My listings | [http://localhost:8080/owner/listings](http://localhost:8080/owner/listings) | Property owner |
| Admin Dashboard | [http://localhost:8080/admin](http://localhost:8080/admin) | Administrator |
| Notifications | [http://localhost:8080/notifications](http://localhost:8080/notifications) | Signed-in users |

## 3. Log in

Open [Log In](http://localhost:8080/login), enter one of the usernames below, and click **Log In**. All three accounts use the password you set in `NESTU_TEST_PASSWORD`. If you skip that step, the app prints a temporary password in the startup terminal.

| Username | Role | After login |
| --- | --- | --- |
| `owner1` | Property owner | Opens **My listings** |
| `student1` | Student | Opens the page that prompted login, or **Home** |
| `admin1` | Administrator | Opens the **Admin Dashboard** |

To switch roles, return to [Log In](http://localhost:8080/login) and click **Log Out**, or use separate browser profiles. If a protected page returns **403**, check that you are signed in with the role listed for that page.

## 4. Use the modules

### Listing module for property owners

1. Sign in as `owner1` and select **Add listing** from **My listings**. This page can start empty because the seeded properties belong to the sample owner.
2. Enter the title, address, room type, distance to UTM Skudai, monthly rent, deposit, description, contact phone, number of available units, and available-from date. Enter `0` for the deposit if none is required. Facilities and tenant preference are optional.
3. Optionally upload up to five JPEG or PNG photos, each at most 2 MB and 12 megapixels. Uploading a new set while editing replaces the existing photos.
4. Click **Save listing**. The listing starts as **Pending** and needs administrator approval before it appears in **Browse Homes**.
5. Use **Edit** to change the property details. Saving details on an approved listing sends it back for review. Use **Availability** to change the units or available-from date while preserving its approval. Setting units to zero changes an approved listing to **Fully booked**. Adding units back restores **Approved**.
6. Use **Deactivate** to hide a listing, or **Reactivate** to send it back for review. Check [Notifications](http://localhost:8080/notifications) for moderation messages.

### Discovery module for visitors and students

1. Open [Browse Homes](http://localhost:8080/listings). You can browse and open listing details as a guest.
2. Search by keyword or filter by area, room type, monthly rent, maximum distance to UTM, facilities, or tenant preference. Select **Available units only** to see rentals with units available today. Click **Filter** to apply your choices or **Reset** to clear them.
3. Use **Sort by** to order results by newest, price, or distance. Click **View Details** to see the property, facilities, rent, deposit, and availability. Browse Homes includes both **Approved** and **Fully booked** listings.
4. To report a listing, sign in as `student1`, open its details, and choose **Report this listing**. Select a reason and submit. Add a description if you select **Other**. You can have one open report per listing.

**Request to Rent** and **Save to Favorites** are disabled in this demo.

### Admin module for administrators

Sign in as `admin1`. The dashboard shows listings waiting for review, open reports, and recent moderation activity.

| Page | How to use it |
| --- | --- |
| [Review Listings](http://localhost:8080/admin/listings) | Open a pending listing and select **Approve listing**, or enter a 10–500 character reason and select **Reject listing**. Approving a listing with zero units makes it **Fully booked**. |
| [Reported Listings](http://localhost:8080/admin/reported) | Choose **Dismiss**, **Request correction**, or **Deactivate**, then click **Apply**. Correction and deactivation require a 10–500 character reason, hide the listing, and close all its open reports. After a correction request, the owner can edit and reactivate the listing to submit it for review again. |
| [Users](http://localhost:8080/admin/users) | Filter by role or status. To suspend a student or owner, provide a 10–500 character reason and click **Suspend**. Use **Reactivate** to restore access. |
| [Reports](http://localhost:8080/admin/summary) | View listing, account, and student report summaries. Select **Export listings (CSV)** to download the listing data. |
| [Activity Log](http://localhost:8080/admin/log) | Review moderation actions and filter them by date. |

### Try all three modules together

1. As `owner1`, create a listing with a unique title, one available unit, and today's available-from date.
2. As `admin1`, open **Review Listings** and approve that listing.
3. As `student1`, search for the title in **Browse Homes**, open the details, and submit a report.
4. As `admin1`, open **Reported Listings** and find the report you just submitted.
