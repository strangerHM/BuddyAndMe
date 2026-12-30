# BuddyAndMe

An Android application (Java + XML) built for Mobile Application Development — originally
submitted as Assignment 2 ("common screens" flow) and extended for Assignment 3 with
adapters, data integration, menus, and navigation components.

It implements a full flow: Welcome → Login → Register / Forgot Password →
Reset Password → Dashboard (Modules tab / Saved Places tab, Navigation Drawer) → Profile → Logout.

## About the App

BuddyAndMe is a lightweight demo app designed around the set of screens that almost
every real-world mobile app needs before a user ever reaches its "real" features — a
splash/welcome screen, account creation, login, password recovery, a home dashboard, and
a profile with logout. Rather than building a single-purpose tool, the goal was to produce
a small, reusable template that shows these common screens working together with proper
navigation and validation, themed around a location-finder concept (the Dashboard's module
cards represent location-related features such as Find My Location, Saved Places, and Map
View).

**Why it was built:** Assignment 2 required demonstrating core Android fundamentals —
multiple Activities, explicit Intent-based navigation, form validation, and both default
and alternative (day/night) resources — inside one cohesive, realistic app rather than
isolated exercises. Assignment 3 then extended the same app with adapters, a real data
source, and the standard Android menu/navigation components (options, context, and popup
menus; tab navigation; a navigation drawer), so the Dashboard went from a set of static
cards to a data-driven, interactive screen — without touching the working Assignment 2
screens.

## Features Implemented

### Assignment 2 — Common Screens
- **Welcome Screen** — displays the app logo/name with Login and Register buttons.
- **Login Screen** — email + password fields, Login button, links to Register and
  Forgot Password. Validates empty fields.
- **Register Screen** — Name, Email, Password, Confirm Password with full validation
  (empty check, email format, password length ≥ 6, password match).
- **Forgot Password Screen** — accepts an email, validates it, and simulates sending
  recovery instructions, then navigates to Reset Password.
- **Reset Password Screen** — New Password + Confirm Password with validation.
- **Profile Screen** — displays the logged-in user's name and email, with a Logout
  button that clears the back stack and returns to Login.

### Assignment 3 — Adapters, Data, Menus & Navigation
- **Dashboard Screen** — now a data-driven screen with two tabs:
  - **Modules tab**: app modules (Find Location, Saved Places, Map View, Search,
    Settings, Profile) shown via a custom `RecyclerView` adapter (`DashboardAdapter`)
    bound to a `DashboardModule` data model.
  - **Saved Places tab**: a list of saved places (Home, Office, Mom's House, Gym,
    University) shown via a default `ArrayAdapter` bound to a `ListView`.
- **Options Menu** — Refresh / About / Logout actions on the Dashboard's toolbar.
- **Context Menu** — long-pressing a module card or saved place opens an Edit/Delete menu.
- **Popup Menu** — tapping the "⋮" icon on a module card opens a Pin/Share menu.
- **Tab Navigation** — `TabLayout` + `ViewPager2` switch between the Modules and Saved
  Places tabs, each backed by its own `Fragment`.
- **Navigation Drawer** — opens from the Toolbar's hamburger icon (`DrawerLayout` +
  `NavigationView`), with a header showing the user's name/email and menu items for
  Dashboard, Profile, and Logout.

### Assignment 4 — Offline Storage, Web Services & WebView

Assignment 4 added three required components on top of the existing Assignment 2/3
screens and flow, without changing any existing UI or navigation.

**1. Offline Storage & Data Synchronization**
- `PreferencesManager.java` — wraps `SharedPreferences` to store small key-value
  settings locally: the last-selected saved place (`last_place`) and a notifications
  flag (`notifications_enabled`).
- `DatabaseHelper.java` — a `SQLiteOpenHelper` subclass managing a local
  `saved_places` table (id, place_name) with full CRUD (`addPlace`, `getAllPlaces`,
  `updatePlace`, `deletePlace`) plus a transactional `replaceAllPlaces()` used during
  cloud sync. Seeds 5 default places (Home, Office, Mom's House, Gym, University) the
  first time the database is created.
- `FirebaseSyncManager.java` — synchronizes the local SQLite `saved_places` table
  with a Firebase Realtime Database path (`savedPlaces/demoUser`). On change, it
  downloads remote data into SQLite; on first run with no cloud data, it uploads the
  local rows instead.
- **Offline behavior**: `SavedPlacesFragment` always reads from and writes to SQLite
  directly, so saved places can be added, edited, and deleted with no internet
  connection at all; Firebase sync simply layers cloud backup on top whenever a
  connection is available.
- Files touched: `PreferencesManager.java`, `DatabaseHelper.java`,
  `FirebaseSyncManager.java`, `SavedPlacesFragment.java`, `google-services.json`.

**2. Web Services & API Integration**
- `MapActivity.java` integrates the free Nominatim (OpenStreetMap) REST API for
  place search: `performSearch()` sends a GET request to
  `https://nominatim.openstreetmap.org/search?format=json&limit=1&q=<place>` on a
  background thread (`ExecutorService`), parses the JSON response with
  `org.json`, and passes the result back into the WebView UI.
- Request/response handling: a required `User-Agent` header and a 1.1-second
  minimum gap between requests are enforced to respect Nominatim's usage policy.
- Error handling: non-200 HTTP responses, empty result sets, and network
  exceptions (timeouts, no connection) are all caught and shown as a friendly
  on-screen message instead of crashing the app; the connection is always closed
  in a `finally` block.
- Tested independently in Postman by sending the same GET request and inspecting
  the JSON response (see "Testing" below).
- Files touched: `MapActivity.java`.

**3. WebView Integration**
- `MapActivity.java` hosts a full-screen `WebView` that loads a bundled local web
  page (`app/src/main/assets/map.html`) — an embedded, self-contained web project
  (HTML/CSS/JS using Leaflet + OpenStreetMap tiles) rather than a hand-built native
  map screen.
- A two-way bridge connects the native app and the web page:
  `webView.addJavascriptInterface(new MapBridge(), "Android")` exposes Java methods
  (`searchPlace`, `requestCurrentLocation`) to the page's JavaScript, and
  `webView.evaluateJavascript(...)` lets Java call back into the page (e.g.
  `showSearchResult(...)`, `showCurrentLocation(...)`) to update the map.
- Files touched: `MapActivity.java`, `app/src/main/assets/map.html`.

**Testing each component**
- *Offline storage*: turn on airplane mode, open Saved Places, add/edit/delete a
  place — changes persist in SQLite immediately; reconnect to Wi-Fi and the same
  data appears under `savedPlaces/demoUser` in the Firebase console.
- *Web service*: open Postman, send `GET
  https://nominatim.openstreetmap.org/search?format=json&limit=1&q=Lahore` with a
  `User-Agent` header, and compare the JSON body to what appears on the in-app map
  after searching "Lahore" from the Search module.
- *WebView*: open the Map View / Find Location / Search modules from the
  Dashboard and confirm the embedded map page loads, responds to searches, and
  (with location permission granted) shows the device's current position.

No existing Assignment 2/3 screens, navigation, or UI were modified to add these
three components.
