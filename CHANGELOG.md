# Changelog

## 3.0.3 - 2026-12-22

Use the `documentId` returned by the upload endpoint when deleting a document. The API now rejects malformed IDs with HTTP 400 before it calls the vector store.

Deletion and document summaries use typed equality filters. Filenames containing quotes are passed as values to Spring AI.

## 3.0.2 - 2026-12-12

The demo now uses Spring Boot 4.1.3, Spring AI 2.0.3, Tomcat 11.0.30 and Open WebUI 0.14.0. PostgreSQL and Open WebUI bind to loopback by default.

If you have data in an existing Open WebUI volume, back it up before upgrading. For a fresh demo, use a separate empty volume.

## 3.0.1 - 2026-10-31

- Update Spring Boot to 4.1.2 and Spring AI to 2.0.2, including Boot-managed Tomcat 11.0.27.
- Exercise document upload, chunking, retrieval and cited chat responses through the HTTP controllers using an in-process model/vector store.
- Run verification for pull requests as well as pushes.
