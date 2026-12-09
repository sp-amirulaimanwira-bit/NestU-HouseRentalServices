# NestU property listing management

The owner screens live at `/owner/listings`. Owners can create listings, edit their own properties, replace photos, update availability, and deactivate or reactivate listings. Deactivation keeps the listing ID and data so other modules can retain related records.

## Run in the VS Code PowerShell terminal

From the repository root, with Java 17 or later installed:

```powershell
cd homeRental
$env:NESTU_DEMO_OWNER_PASSWORD = 'choose-a-local-password'
.\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=listing-demo'
```

Open <http://localhost:8080/owner/listings> and sign in as `demo-owner` with the password you set. Demo listings persist in the H2 database under `homeRental/.listing-demo/`. Run `.\mvnw.cmd test` from `homeRental` to run the project tests.

## Listing rules

- Duplicate titles and addresses are checked per owner, ignoring case and repeated whitespace.
- New listings and reactivated listings are pending moderation. Saving property details on an active listing resubmits it for review. Details edited on an inactive listing stay inactive until reactivation.
- Availability-only edits preserve approval. An approved listing with zero units becomes fully booked. A fully booked listing with units available becomes approved again.
- Add up to five JPEG or PNG photos of at most 2 MB and 12 megapixels each. A new selection replaces the existing photos.

## Team integration

- **Accounts** can use the main Spring Security login at `/login` with `ROLE_OWNER` for property owners. The listing module uses the authenticated principal name as the owner key, so use a stable, unique name. The listing security chain has order 10 and matches only `/owner/listings/**`. Coordinate chain ordering if the team's login configuration also matches these URLs.
- **Search** can query `PropertyListingRepository` for `ListingStatus.APPROVED` and apply the search filters. Include `FULLY_BOOKED` explicitly if the search design needs to show reviewed listings that have zero units. The included photo route is for the listing owner.
- **Moderation** can load pending listings through the same repository and call `approve()` or `reject()` in an authorized administrator transaction. `approve()` takes the current units into account.
- **Booking** can update the shared listing in a transaction through `setAvailability()`. The listing has an optimistic-lock version so concurrent changes can be detected.
- Set the team's datasource and schema management outside the `listing-demo` profile when integrating. The demo profile uses a local H2 file for independent testing.
