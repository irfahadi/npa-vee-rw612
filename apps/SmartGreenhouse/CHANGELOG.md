# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

 - Edge broker (2-broker mode): connect with `cleanSession=false` so the agent's QoS1
   status/result messages and the sink's subscriptions survive a short edge disconnect.
 - Edge outbound queue (commands sink -> agent / actuators): a message is removed only
   after `publish()` succeeds; while the edge broker is down it stays queued and is retried
   after reconnect. Messages older than 30 s are dropped with a `Edge outbound TIMEOUT`
   warning (counted in `dropCount`) so the robot never executes a stale command.
   Previously the message was dequeued first and silently lost when the edge client was
   disconnected.

## [M.m.p] - YYYY-mm-dd

### Changed

  - List here changes in existing functionality

### Added

  - List here the new features.

### Deprecated

  - List here soon-to-be removed features.

### Fixed

  - List here any bug fixes

### Security

  - List here case of vulnerabilities
