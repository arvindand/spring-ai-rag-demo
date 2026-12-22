package com.arvindand.rag.service;

/** Thrown when a document id is not a canonical (lowercase, hyphenated) UUID. */
public class InvalidDocumentIdException extends IllegalArgumentException {

  public InvalidDocumentIdException() {
    super("Document id must be a canonical UUID.");
  }
}
