# Restriction model

Focus targets selected for this product: Instagram, games, YouTube, Facebook and Reddit.

Prototype 0.1 is not an app blocker and does not yet hide apps. A normal launcher cannot stop every possible route into another app. Usage access observes activity; it does not grant package-suspension or force-stop powers. Notification access is a separate special permission. We will not misuse AccessibilityService as a hidden blocker.

YouTube Shorts is not independently exposed as a normal launchable package. Restricting YouTube means restricting the whole YouTube app. Stronger package suspension generally requires device-owner/profile-owner privileges, which are not assumed on a personal phone. Enforcement must be reversible, opt-in and accurately described.
