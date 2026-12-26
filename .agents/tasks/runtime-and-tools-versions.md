---
slug: runtime-and-tools-versions
branch: claude/runtime-and-compiler-versions-a7a219
owner: claude
status: in-review
started: 2026-12-24
---

# Two versions in `time`: `runtimeVersion` and `toolsVersion`

## Context

Released POMs must not depend on snapshots (summit issue 11). `time` holds libraries and tools
under one version, so releasing it early publishes tools built against snapshots of the Compiler.
With two versions, a wave visits `time` twice: the runtime first, the tools after `compiler` and
`validation-compiler`.

| Version | Modules | Marker |
|---|---|---|
| `runtimeVersion` | `time`, `time-java`, `time-kotlin`, `testlib` | `io.spine:spine-time` |
| `toolsVersion` | `gradle-plugin`, `validation` | `io.spine.tools:time-gradle-plugin` |

The name `toolsVersion` avoids confusion with the version of the Spine Compiler.
It covers build-time tools of any kind, not only plugins.

The build files confirm this split: no runtime module depends on a tool module.

## The rule

Each part is judged on its own:

| Code of the part | Its version | Result |
|---|---|---|
| unchanged | unchanged | not published remotely, not an error |
| changed | advanced | published |
| changed | unchanged | **the check fails** |
| unchanged | advanced | published (a release, or new dependencies) |

If both parts change, both versions must advance. If neither does, nothing is published remotely.
Local builds publish both parts to Maven Local anyway, e.g., to debug `master` without a new version.
There is **no `versionToPublish`**, not even as an alias.

`validation-tests` publishes nothing, so it belongs to no part, and its changes need no bump.
Every module must be in a part or in the `unpublished` list, so that a new one is not forgotten.
The same will apply to `docs` and the test modules of `validation`.

*Code of a part* is `src/main` and `build.gradle.kts` of its modules. Tests, docs, and
dependency versions in `buildSrc` do not count: those versions are shared by both parts, so the
build cannot tell which one they concern. Whoever updates them decides which version to advance.

## Answers

### 1. Uses of `versionToPublish`

| Place | Becomes |
|---|---|
| root `allprojects { version = … }` | the version of the module's part; the root project gets `runtimeVersion` |
| `gradle-plugin` metadata: `lib`, `javaExtensions`, `kotlinExtensions`, `testLib` | runtime |
| `gradle-plugin` metadata: `validation` | tools |
| `tests`: `Time.gradlePlugin(…)`, `version` | tools |
| `tests`: `Time.lib(…)`, `Time.javaExtensions(…)` | runtime |
| `docs/dependencies/pom.xml` header | runtime, from the root project |
| `buildSrc` main code | reads `project.version`, no change |

### 2. Publishing only what advanced

A version *advanced* if it differs from the one in `version.gradle.kts` of the base:

- push to `master` on CI: the `before` commit of the push event, fetched with depth 1, as the
  checkout is shallow. A re-run gets the same answer;
- `Version Guard` on CI: `origin/<base>`, which the workflow fetches;
- local build: the closest merge base with `origin/master`, `origin/main`, or a release line.

For a part that did not advance, publishing to remote repositories is disabled. On CI, so is
publishing to Maven Local: the integration tests take that part from the registry, as users do.
A local build publishes it to Maven Local, replacing a stale copy, if its code has not changed.
If the base is unknown (e.g. the Ubuntu build of a PR), everything stays enabled as now, and
`publicationState` still stops a push that would overwrite something.

When nothing advanced, `Publish` must end green. The workflow does so if the state is `published`,
so `PublicationState` reports it when all uploads are disabled.

This needs `PublicationState` and the attestation to ignore disabled uploads. `config` PR 867
(merged, not pulled into `time`) does that. Its `buildSrc/.../publish` files and tests are copied
unchanged, without `./config/pull`, which also moves all dependency versions.

### 3. Tools released after the runtime

`project(":time")` stays. It has `runtimeVersion`, so the recorded metadata refers to the
released runtime. (`time-gradle-plugin` has no project dependency; the POM of `time-validation`
declares none.) The rule above ensures that the runtime sources equal the released ones, merge by
merge. Two more checks run when the tools advance:

- a `runtimeVersion` that did not advance must exist in the registry;
- a release `toolsVersion` requires a release `runtimeVersion`.

Each version is looked for only in the repository it is published to, snapshots or releases.
A local build does not look again until something in the last passed check changes, such as
a version. The check is recorded in `.gradle/spine/verified-versions.txt`. CI builds always look.

On a push, `publicationState` depends on the check, so `Publish` fails if:

- code changed, but its version did not. This happens when two PRs set the same version;
- a version that did not advance is missing from the registry, e.g., after a failed `Publish`.

### 4. Version checks

| Check | Effect |
|---|---|
| `Version Guard` | Runs `checkVersionIncrement` by name. A root task of this name applies the rule to both parts |
| `IncrementGuard` | Requires a bump in every PR, and finds the property by its *value*, which is ambiguous when both are `2.0.0-M2`. Removed from `time`; the root task replaces it |
| `version-bumped`, local publish hook | Find no version property, print a note, and do not block. The root task guards local publishing instead |
| `bump-version`, `api-discovery` | Do not know the new names until updated in `agents` |
| `revalidate-versions.sh` | Does nothing without a known property. Two PRs with the same bump are caught by the check in `Publish`, not before the merge, until `config` is updated |
| `cascade` | Reads `versionToPublish` of `time`, so **it must be updated before the next wave** |

### 5. Changes of `config` code, made here first

Made in `buildSrc` of `time`, to be proposed to `config` once they work:

1. `Time.kt`: `runtimeVersion`, `toolsVersion`, and `version` = `runtimeVersion` (it overrides
   `Dependency.version`). `validation` and `gradlePlugin` default to `toolsVersion`. Both
   values stay `2.0.0-SNAPSHOT.255`, as now. `cascade` then tracks two pins, as for `Validation`.
2. `VersionGroup.kt`, `VersionBase.kt`, and `CheckVersionGroups.kt`, new: the rule above, for
   any repository with several versions. Repositories with one version keep using `IncrementGuard`.
   Before moving it to `config`: it looks for published versions in Artifact Registry only, so it
   does not suit modules that publish elsewhere, or to Maven Local only. `time` has none.
3. `PublicationState`: the "nothing to publish" case.
4. `Cli`: running commands at configuration time, and commands that may fail.
5. `Git`, new: runs Git commands via `Cli`. `Repository` and `VersionGradleFile` use it too.

**Do not run `./config/pull` in `time` until `config` has these changes.** It would overwrite
items 1, 3, 4, `Repository`, and `VersionGradleFile`; the new files would survive. `cascade` pulls
in each wave, so `config` must be updated before the next one.

Outside `buildSrc`, so left for later: `revalidate-versions.sh` in `config` (judge each version
on its own), and in `agents`: `version-bumped`, `bump-version`, `api-discovery`, and the version
policy, which now asks for a bump in every PR.

## Implementation

1. `.agents/tasks/runtime-and-tools-versions.md`: this plan, as `AGENTS.md` requires.
2. `version.gradle.kts`: the two properties. Both become `2.0.0-M2-SNAPSHOT.002`, since `.001` is
   published and the build files of both parts change here.
3. `buildSrc`: the publishing files of `config` PR 867, then the changes from section 5, with
   tests. The new files detect what advanced, disable the publishing tasks, and add the
   root `checkVersionIncrement` task, on which publishing to Maven Local depends in local builds. They reuse
   `VersionGradleFile`, `IncrementGuard.isIncrement`, and `MavenMetadata`.
4. `build.gradle.kts`, `time/`, `gradle-plugin/`, `tests/build.gradle.kts`: per the table in 1.
5. Dependency reports, regenerated by the build.

`README.md` needs no change.

## Verification

- `./gradlew build dokkaGenerate`, and the `buildSrc` tests.
- Two different throwaway versions with `publishToMavenLocal`, redirected by
  `-Dmaven.repo.local` to the scratchpad, so `~/.m2` gets none of them. Check the version of every
  module, both POMs, and the metadata in the plugin JAR.
- In a throwaway clone in the scratchpad, each row of the rule for each part; both versions equal
  with only the tools advancing; nothing advancing; a simulated push event.
- `build` itself publishes `2.0.0-M2-SNAPSHOT.002` to `~/.m2` for the integration tests, as every
  build here does. That version is removed afterwards.

## Log
- 2026-12-24 — plan approved, executing
- 2026-12-24 — implemented and verified; awaiting review of the diff
- 2026-12-24 — fixed the findings of the pre-PR review
