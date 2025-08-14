# PDF Verification Service

The PDF Verification Service is a small, standalone tool designed to decrypt symmetrically encrypted ZIP files that contain digitally signed PDF documents.

The tool operates under the following assumptions:
* The ZIP files are encrypted using symmetric authenticated encryption, as specified in the section "Streamable Symmetric Encryption and Decryption for Dataset Security" of the system specification.
* The enclosed PDF files are digitally signed using the PKCS Cryptographic Message Syntax.

The service first performs symmetric decryption of the ZIP file and then verifies the digital signatures of the contained PDF files using a trusted digital certificate.

## Typical Use Case - Decryption and Signature Verification of PDF Voting Cards in the Print Office

A typical use case of the PDF Verification Service is the decryption and verification of PDF voting cards delivered to the print office.

The [Voting Card Print Service](https://gitlab.com/swisspost-evoting/e-voting/voting-card-print-service) digitally signs the PDF files using a direct trust keystore and encrypts the ZIP archives using symmetric authenticated encryption. 
The creation and use of direct trust keystores are described in the "Channel Security" section of the system specification.


In a process involving a strict four-eyes principle, the print office transfers the encrypted ZIP files to a secure, hardened offline computer and runs the PDF Verification Service to decrypt the ZIP files and verify the digital signature.
The print office ensures the authenticity and integrity of the PDF Verification Service by applying the [trusted build](https://gitlab.com/swisspost-evoting/e-voting/e-voting-documentation/-/blob/master/Trusted-Build/Trusted%20Build%20of%20the%20Swiss%20Post%20Voting%20System.md?ref_type=heads) procedures.

## Usage

The PDF Verification Service operates in three main steps:

1. Import and Validation of Certificate
   - The user imports the certificate that will be used to verify the digital signature. It is assumed that the user has a means to validate the trustworthiness of this certificate.
2. Selection of Encrypted Files
   - The user selects the ZIP files to be verified. Each ZIP archive must contain a PDF document and its corresponding digital signature in .p7 format, in accordance with the PKCS Cryptographic Message Syntax.
3. Decryption of ZIP file and Verification of Digital Signature
   - The user provides the decryption password, which must have been received through a trusted channel. 
   - The application then decrypts the ZIP archive, extracts the contents, and verifies the digital signature. Upon successful verification, the user can save the decrypted PDF.
  
## Test Data

Test data is available in the [testdata repository](https://gitlab.com/swisspost-evoting/e-voting/testdata).

## Development

The PDF Verification Service has a SpringBoot backend and an Angular frontend, deployed on Electron. The frontend interacts with the backend via HTTP calls.

```
mvn clean install
```

## Additional Documentation

| Name                      | Link                                                                                                                                                                                                                            |
| ------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| System Specification      | [System Specification](https://gitlab.com/swisspost-evoting/e-voting/e-voting-documentation/-/blob/master/System/System_Specification.pdf?ref_type=heads)                                                                       |
| Voting Card Print Service | [Voting Card Print Service](https://gitlab.com/swisspost-evoting/e-voting/voting-card-print-service)                                                                                                                            |
| Trusted Build Concept     | [Trusted Build of the Swiss Post Voting System](https://gitlab.com/swisspost-evoting/e-voting/e-voting-documentation/-/blob/master/Trusted-Build/Trusted%20Build%20of%20the%20Swiss%20Post%20Voting%20System.md?ref_type=heads) |
| Test Data                 | [Testdata Repository](https://gitlab.com/swisspost-evoting/e-voting/testdata)                                                                                                                                                   |
## Changelog
An overview of all major changes within the published releases is available [here.](CHANGELOG.md)
