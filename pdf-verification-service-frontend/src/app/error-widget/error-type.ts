/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
export enum ErrorType {
  INVALID_CERTIFICATE = "INVALID_CERTIFICATE",
  ARCHIVE_IS_NOT_A_ZIP = "ARCHIVE_IS_NOT_A_ZIP",
  NO_VALID_FILE_SELECTED = "NO_VALID_FILE_SELECTED",
  INVALID_PASSWORD = "INVALID_PASSWORD",
  ARCHIVE_CONTAINS_DIRECTORY = "ARCHIVE_CONTAINS_DIRECTORY",
  ARCHIVE_CONTAINS_TOO_MANY_FILES = "ARCHIVE_CONTAINS_TOO_MANY_FILES",
  ARCHIVE_WITH_SAME_NAME = "ARCHIVE_WITH_SAME_NAME",
  MISSING_PDF = "MISSING_PDF",
  MISSING_P7 = "MISSING_P7",
  UNEXPECTED = "UNEXPECTED",
}

export function getErrorTypeFromString(errorString: string): ErrorType {
  if (Object.values(ErrorType).includes(errorString as ErrorType)) {
    return errorString as ErrorType;
  } else {
    return ErrorType.UNEXPECTED;
  }
}
