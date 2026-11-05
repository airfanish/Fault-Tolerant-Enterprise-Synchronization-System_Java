
# Email Case Synchronization System

## Project Overview
This Java capstone project simulates synchronization of work-item information between Microsoft Outlook and Dynamics 365. Its purpose is to reduce duplicate administrative work and inconsistent records across two systems.

The application uses simulated, in-memory services rather than live Microsoft APIs.

## Core Functionality
- Synchronizes work items between simulated Outlook and Dynamics 365 services.
- Prevents duplicate work-item creation.
- Maintains assignment and status consistency.
- Validates work-item input.
- Queues pending updates during simulated service outages.
- Retries queued updates after service recovery.

## Testing
Testing is performed through the `SyncManagerTest` Java test harness.

The test cases cover:
- Synchronization and duplicate prevention
- Assignment and status consistency
- Invalid input handling
- Offline service behavior
- Pending-update recovery
- Simultaneous outage prevention
- Performance testing with a 10-item workload

## Source Control Management
Git is used to maintain project history and stable baselines.

- `master`: Stable project branch
- `feature/final-validation`: Branch for final validation and documentation changes
- `v1.0`: Tagged baseline containing synchronization, recovery, and performance tests

Changes are developed and verified on a feature branch before being proposed for integration into `master` through a pull request.

## Recovery and Risk Mitigation
Git commit history allows earlier versions to be inspected and restored. Tagged baselines identify known tested versions, while feature branches isolate changes from the stable branch.

The private GitHub repository provides a remote copy of committed project files. Pull requests support reviewing changes before integration.
