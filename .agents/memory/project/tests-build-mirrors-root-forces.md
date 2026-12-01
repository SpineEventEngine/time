---
name: tests-build-mirrors-root-forces
description: The standalone `tests` build keeps its own `force(...)` lists that mirror the root `build.gradle.kts`; change both together.
metadata:
  type: project
  since: 2026-12-01
---

`tests/` is a standalone Gradle build (run by the root `integrationTests` task) that shares
`buildSrc` through the `tests/buildSrc -> ../buildSrc` symlink, but has its own
`tests/build.gradle.kts`. Its `buildscript` and `configurations` blocks carry `force(...)`
lists that largely duplicate those in the root `build.gradle.kts`.

**Why:** When a `buildSrc` refresh deprecates a coordinate, both scripts start warning, but a
search limited to the root script (or truncated with `head`) finds only one of them. In the
issue #203 PR, `Logging.middleware` and `ToolBase.gradlePluginApiTestFixtures` were removed from
the root script first, and two reviewers had to point out the copies in `tests/build.gradle.kts`.

**How to apply:** Whenever you add, remove, or rename an entry in a root `force(...)` list, grep
the whole repo (`grep -rn <symbol> --include='*.kts' .`, without truncating) and apply the same
change to `tests/build.gradle.kts`. Then run `./gradlew build` so `integrationTests` checks
the nested build, and look for `w:` lines in `tests/_out/debug-out.txt`.
