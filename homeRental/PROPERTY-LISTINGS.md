# NestU property listing management

The main dashboard is available at `/` and `/dashboard`. Choose **Browse Homes** to open public discovery or **Manage Listings** to open `/owner/listings`. Owners can create listings, edit their own properties, replace photos, update availability, and deactivate or reactivate listings. Deactivation keeps the listing ID and data so other modules can retain related records.

## Run in the VS Code PowerShell terminal

From the `homeRental` directory, start the app with Java 17 or later.

```powershell
.\mvnw.cmd spring-boot:run
```

Open <http://localhost:8080/> and choose **Manage Listings**. Visitors can manage listings for the shared owner key, which defaults to `owner`. With the default in-memory H2 database, data lasts for the current run. Configure a persistent datasource if listings need to survive a restart.

To reopen data from an earlier listing run, set `SPRING_DATASOURCE_URL` to `jdbc:h2:file:./.listing-demo/nestu` and `SPRING_JPA_HIBERNATE_DDL_AUTO` to `update` before starting the app. Set `NESTU_LISTINGS_OWNER_KEY` to the original owner username if it differs from `owner`.

## Listing rules

- Duplicate titles and addresses are checked per owner, ignoring case and repeated whitespace.
- New listings and reactivated listings are pending moderation. Saving property details on an active listing resubmits it for review. Details edited on an inactive listing stay inactive until reactivation.
- Availability-only edits preserve approval. An approved listing with zero units becomes fully booked. A fully booked listing with units available becomes approved again.
- Add up to five JPEG or PNG photos of at most 2 MB and 12 megapixels each. A new selection replaces the existing photos.

## Team integration

- **Accounts** use the signed-in username as the owner key when a session is present. Anonymous visits use the configured shared owner key. The listing security chain has order 10 and covers the listing routes.
- **Search** can query `PropertyListingRepository` for `ListingStatus.APPROVED` and apply the search filters. Include `FULLY_BOOKED` explicitly if the search design needs to show reviewed listings that have zero units. The included photo route is for the listing owner.
- **Moderation** can load pending listings through the same repository and call `approve()` or `reject()` in an authorized administrator transaction. `approve()` takes the current units into account.
- **Booking** can update the shared listing in a transaction through `setAvailability()`. The listing has an optimistic-lock version so concurrent changes can be detected.
- Set the team's datasource and schema management when integrating.

## Shared appearance

Discovery and Manage Listings use the same theme in `static/css/site.css`. New Thymeleaf pages can use the shared fragments in `templates/layout/site.html`.

```html
<head th:replace="~{layout/site :: head('Module title', null)}"></head>
<body>
  <header th:replace="~{layout/site :: navbar('')}"></header>
  <main class="container pg">
    <!-- Module content -->
  </main>
  <footer th:replace="~{layout/site :: footer}"></footer>
</body>
```

Pass a stylesheet path such as `'/css/owner-listings.css'` instead of `null` when a module needs additional styles.
