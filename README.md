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
- **Navigation
