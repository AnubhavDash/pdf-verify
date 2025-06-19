# PDF verification service

This tool is used to decrypt voting cards provided to the printer and to verify their validity using the canton certificate.

The tool operates in three main steps:

1. Import and Validation of Canton Certificate
  - The user imports and validates the canton certificate.
  - This validation process involves four eyes (dual control).
2. Selection of Encrypted PDFs
  - The user selects the encrypted PDF files.
  - Each file contains a ZIP archive that includes the actual PDF and its digital signature.
3. Decryption and Verification
  - The user enters the decryption password.
  - The application decrypts the archives, extracts the files, and verifies the signature.
  - Once validated, the user can save the decrypted PDFs onto a USB stick for printing.

