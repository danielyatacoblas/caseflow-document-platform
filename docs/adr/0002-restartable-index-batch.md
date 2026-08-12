# ADR 0002: Restartable search indexing batch

- Status: accepted
- Date: 2026-08-11

Case changes append queue records. The scheduled batch processes at most 50
records in creation order, marks successes, and retains failures for five
attempts. Reindexing is idempotent because the OpenSearch document ID is the
case ID.
