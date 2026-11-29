# Session detection: implementation notes

Unscroll combines foreground app events with per-app NetworkStatsManager counters. Foreground events identify the selected app; byte-counter deltas determine whether its measured activity qualifies. A qualifying rate is at least 200 KiB per minute, calculated using the actual monotonic elapsed interval.

The service reuses its single daily usage snapshot for both session detection and budget monitoring. Mobile and Wi-Fi deltas are combined only for session classification. The dashboard totals, daily mobile and Wi-Fi readings, and mobile-only budget comparisons remain separate.

A window is **ACTIVE** when valid network data reaches the threshold, **INACTIVE** when aligned, comparable mobile and Wi-Fi readings show a nonzero rate below the threshold, and **UNKNOWN** when readings are missing, stale, unchanged, duplicated, reset, or cannot be compared safely. UNKNOWN earns no activity time and is not treated as zero. Two adjacent fresh ACTIVE windows for the same foreground package are required before either window is credited. Confirmed session time accumulates only credited window durations. A gap longer than the configured idle gap ends the session and clears its intervention-stage state.

Existing foreground-derived duration is not migrated into network-confirmed duration. During the one-time migration, the prior intervention-stage mask is retained only if the old session is still within the configured idle gap and a monitored app is foreground. Counter baselines start fresh. Service restarts also establish fresh baselines so traffic during downtime is not counted.

## Measurement limits

NetworkStatsManager provides best-effort per-app network usage estimates. Android may delay or bucket statistics, and behavior can vary by Android version and device manufacturer. It does not guarantee a fresh reading on every sampling cycle or reveal when each byte was transferred. This detector therefore estimates sustained network activity; it does not directly observe scrolling and cannot promise real-time session detection. Missing or ambiguous data pauses confirmed-time accumulation until comparable readings return.

The dashboard's daily estimated scrolling-time value remains **N/A**. Confirmed network-active session duration is not converted into a daily scrolling estimate because the project has no validated data-to-time conversion method.
