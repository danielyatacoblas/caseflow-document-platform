# ADR 0001: Separate metadata, objects and search

- Status: accepted
- Date: 2026-08-11

PostgreSQL owns case workflow and document metadata. MinIO owns immutable file
bytes, while OpenSearch is a rebuildable read model. Upload metadata is written
only after object storage accepts the stream. Search failures leave queue items
pending for retry and never roll back valid case data.
