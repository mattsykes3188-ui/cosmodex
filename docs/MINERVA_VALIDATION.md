# Minerva OS — RC151 validation gate

Automated integration here means JVM-level composition of local policies, not device UI instrumentation.

## Physical acceptance checklist (not yet executed)
- Install signed APK on Samsung S24 FE; confirm version and upgrade preserves preferences.
- Mouse: click, drag, resize, scroll, right click, keyboard; switch touch/VR without input traps.
- Shizuku: open three apps, disconnect, reconnect, explicitly restore layout. Check app launch and no unexpected fourth window.
- Voice: opening apps, stop listening, negative commands, Fish Audio fallback, Spotify media controls.
- Character: HD animations, follow, touch, hidden/reappear, thermal texture reduction.
- Environments: beach, cinema, loft; rain and shader rendering; ambient sound; switching repeatedly.
- Performance: record FPS, P95 frame interval, battery temperature and RAM over a 20-minute session; stop if device becomes hot or protection activates.
- Verify no involuntary app relaunch or background microphone/audio after leaving Minerva.

Do not designate stable 1.0 based solely on JVM tests. Record device results and remaining limitations first.
