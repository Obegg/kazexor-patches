# Full-Speed Background Network — integration checkpoint

The scheduling policy component is adapted from `mjyoke1111/gphotos-ultimate`
(`extensions/shared/library/.../FullSpeedSchedule.java`) and retains its GPL-3.0
copyright and source attribution.

This checkpoint ports the pure-Java policy evaluator and adds focused regression
coverage for the stock-first OFF gate, overnight windows, all-day windows, and
Wi-Fi/charging guards.

The complete upstream feature also includes a foreground `dataSync` service,
schedule receiver, timed-boost alarms, runtime settings UI, manifest registration,
and traffic/thermal monitoring. Those Android lifecycle and UI components are
not included in this checkpoint; they require integration with Photos Aurora's
own settings and lifecycle APIs before the feature can be advertised as shipped.

No Gradle build, APK patch, or device test was run for this checkpoint.
