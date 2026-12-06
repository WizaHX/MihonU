# MihonU differences

Upstream base: **Mihon v0.21.3**.

## Last-read date

- Retain a manga's last-read date when chapters or their history disappear.
- Reading advances the saved date. Explicit history deletion recalculates or clears it.
- Library uses the saved date when chapter history has no date.
- Source migration copies the date; backup restore keeps the newer date.
- Backups include the date even when chapter history is excluded, using protobuf field **10000**.
- Store dates in `mihonu_last_read`, keyed by source ID and manga URL.
  Upstream tables and numbered migrations are unchanged.

Files:
- `Manga.kt`, `MangaUpdate.kt`, `MangaMapper.kt`, `MangaRepositoryImpl.kt`
- `HistoryRepository.kt`, `HistoryRepositoryImpl.kt`, `RemoveHistory.kt`, `HistoryViewModel.kt`
- `mihonuLastRead.sq`, `manga.sq`, `libraryView.sq`, `DatabaseBindings.kt`
- `MigrateMangaUseCase.kt`, `MangaBackupCreator.kt`, `BackupManga.kt`, `RestoreRepositoryImpl.kt`

## Library refresh

Disable pull-to-refresh in the library. Manual updates and manga-page refresh are unchanged.

File: `LibraryContent.kt`.

## App identity and releases

- Application ID `app.mihonu`, app name MihonU, fork repository/release links and crash text.
- Telemetry and automatic updater disabled; correct the no-op manifest filename.
- Manual signed release workflow appends `-1`, `-2`, etc. to release tags, APK filenames
  and the installed version name shown in About. Android version codes follow upstream.

Files: `app/build.gradle.kts`, `strings.xml`, `CrashScreen.kt`, `AboutScreen.kt`,
`AppUpdateChecker.kt`, `gradle.properties`, `telemetry/build.gradle.kts`,
`.github/workflows/release-mihonu.yml`.
