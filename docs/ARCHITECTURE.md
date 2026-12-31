# Architecture — prototype 0.1

Single-activity Kotlin app using Jetpack Compose.

- MainActivity: entry point and navigation state.
- HomeScreen: minimal AMOLED launcher surface.
- AppDrawer: installed launcher-activity discovery and search.
- SetupScreen: user-directed Android settings and capability status.

Planned boundaries: AppCatalog, UsageMonitor, RestrictionPolicy, optional NotificationListenerService and local preferences. Usage access, notification access and default-home selection are separate user-controlled Android settings. Usage data stays local; no account, backend, ad SDK or telemetry is included.
