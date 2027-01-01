# Release Notes — v1.9.0

## Highlights

A maintenance release. It moves vapi4k to **Kotlin 2.5.0**, **Ktor 3.6.3**, and **common-utils 6.2.0**, and
`vapi4k-dbms` now ships the **PostgreSQL JDBC 42.7.15** security release. A new `make advisories` target checks every
library vapi4k ships for security advisories, before each Maven Central release and every week in CI.

There are no vapi4k API or wire-format changes. The changes that can reach your build come through Kotlin and the
dependencies vapi4k exports; see **Upgrading from 1.8.2**.

## Upgrading from 1.8.2

- **Kotlin 2.4 or newer.** The published artifacts carry Kotlin 2.5 metadata, so your project needs Kotlin 2.4 or
  newer to compile against vapi4k.
- **common-utils 6.x.** `vapi4k-utils` exports common-utils' `json-utils` as an `api` dependency, and this release
  moves it from `5.1.1` past a [major release](https://github.com/pambrose/common-utils/releases/tag/6.0.0) to
  `6.2.0`. 6.x is not binary compatible with 5.x: recompile any code, and upgrade any library, that was compiled
  against common-utils 5.x. `json-utils` removes only the `JsonElementUtils` object, and `parseJson()` errors no longer
  quote the input.
- **Micrometer 1.18.1.** `vapi4k-core` and `vapi4k-dbms` export Micrometer as an `api` dependency, so your build gets
  `micrometer-core` 1.18.1, one minor version ahead of the 1.17.2 that Ktor 3.6.3's `ktor-server-metrics-micrometer`
  is built against.

## Changes

### Dependencies

- Kotlin `2.4.21 → 2.5.0`
- Ktor `3.6.0 → 3.6.3`
- kotlinx-serialization `1.11.0 → 1.13.0`. `vapi4k-utils` exports it as an `api` dependency. 1.12.0 began wrapping
  exceptions thrown by serializers, and 1.13.0 reverted that, so exceptions reach your code as they did with 1.11.0.
- common-utils `5.1.1 → 6.2.0`
- kotlin-logging `8.0.4 → 8.0.7`
- logback `1.6.5 → 1.6.10`
- Micrometer `1.17.1 → 1.18.1`
- Exposed `1.5.1 → 1.6.2`
- PostgreSQL JDBC `42.7.14 → 42.7.15`, a [security release](https://github.com/pgjdbc/pgjdbc/releases/tag/REL42.7.15)
  that `vapi4k-dbms` ships as a runtime dependency. It fixes SQL injection through JDBC escapes and simple query mode,
  connections that fell back to no TLS or skipped certificate checks, and denial of service from a hostile server.
  Every fix affects 42.7.14.
- Flyway `13.10.0 → 13.15.0`
- Kotest `6.2.5 → 6.3.0`
- Testcontainers `1.21.4 → 2.0.5`

### Fixes

- `RequestContext.toString()` and `ResponseContext.toString()` printed each other's label, and `RequestContext` printed
  its request under `Response:`. Each now names itself, and the request prints under `Request:`.

### Build tooling

- Gradle `9.8.1 → 9.9.4`
- Dokka `2.2.0 → 2.3.1`
- kotlinter `5.7.0 → 6.0.0`. The build applies `org.jmailen.kotlinter` directly, with its reporters set in the root
  build, instead of through the `com.pambrose.kotlinter` convention plugin.
- detekt `2.0.0-alpha.6 → 2.0.0-alpha.8`. Its `StringShouldBeRawString` rule, on by default since `2.0.0-alpha.7`, is
  disabled: the strings it flags use `\n`, `\t` and `\"` on purpose.
- ben-manes versions plugin `0.66.0 → 0.67.0`

### Tests

- The `vapi4k-dbms` tests use Testcontainers 2: the `org.testcontainers:testcontainers-postgresql` artifact replaces
  `org.testcontainers:postgresql`, and `PostgreSQLContainer` moves to `org.testcontainers.postgresql`. The build no
  longer sets `DOCKER_API_VERSION` and `-Dapi.version=1.44` for Docker Desktop, because Testcontainers 2 tries Docker
  API 1.44 before falling back to 1.32.

### CI & security

- **Advisories:** a new `advisories` workflow runs `make advisories` every Monday.
- **Action upgrades:** setup-java v6.3.0, setup-gradle v6.5.0, upload-artifact v7.0.2, download-artifact v8.0.2,
  upload-pages-artifact v5.0.1, codecov-action v7.2.0, and zizmor-action v0.9.2. setup-gradle v6.4.1 was a security
  release for [GHSA-chpw-2mqm-95cc](https://github.com/gradle/actions/security/advisories/GHSA-chpw-2mqm-95cc), which
  affects the dependency graph's `download-and-submit` mode. The workflows here don't submit a dependency graph, so
  they were not exposed.
- setup-java v6.3.0 no longer registers the Java problem matcher by default, so the test job no longer adds compiler
  annotations to pull requests.
- zizmor-action v0.9.2 runs zizmor 1.33.1. It finds nothing in the workflows.

### Build & Makefile

- `make advisories` checks the libraries every module ships against GitHub's advisory database and the advisories each
  library's own project published, which the database, and so Dependabot, can lack. It runs the
  `com.pambrose.advisories` Gradle plugin and needs a logged-in `gh`. `make publish-maven-central` runs it before it
  publishes.
- `make publish-snapshot` and `make publish-maven-central` read the Maven Central user token from the macOS keychain,
  as they already read the signing key's passphrase, and pass it only to the publishing command as the plugin's
  `mavenCentralUsername` and `mavenCentralPassword`. Before publishing with them, add the token's name and password
  once:

  ```bash
  security add-generic-password -a maven-central -s maven-central-username -U -w
  security add-generic-password -a maven-central -s maven-central-password -U -w
  ```

  Each command prompts for the value, so it stays out of the shell's history. Both targets stop before Gradle runs,
  naming the entry, when either is missing or empty.

### Documentation

- The JsonElement page on the website links to common-utils' `json-utils` API docs. Its link named the
  `JsonElementUtils` object, which common-utils 6 removes, and pointed at a page that doesn't exist.
- `llms.txt` lists the current key dependency versions, common-utils `json-utils` 6.x, and `make advisories`.

## Full Changelog

https://github.com/vapi4k/vapi4k/compare/1.8.2...1.9.0
