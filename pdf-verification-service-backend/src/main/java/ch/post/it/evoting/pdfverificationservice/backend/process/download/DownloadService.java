/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.download;

import static com.google.common.base.Preconditions.checkState;
import static java.nio.file.StandardOpenOption.READ;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.pdfverificationservice.backend.process.WorkingStorageRepository;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.Phase;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.PhaseService;

@Service
public class DownloadService {

	private static final String ZIP_PATH_SEPARATOR = "/";

	private static final Logger LOGGER = LoggerFactory.getLogger(DownloadService.class);
	private static final Path PDF_DIRECTORY = Path.of("voting-cards-pdf");
	private static final Path SIGNATURE_DIRECTORY = Path.of("voting-cards-signatures");
	private final WorkingStorageRepository workingStorageRepository;
	private final PhaseService phaseService;

	public DownloadService(final WorkingStorageRepository workingStorageRepository, final PhaseService phaseService) {
		this.workingStorageRepository = workingStorageRepository;
		this.phaseService = phaseService;
	}

	public ImmutableByteArray download() {
		checkState(Phase.SIGNATURE_CHECK.equals(phaseService.getSessionPhase()));

		LOGGER.debug("Creating zip file with decrypted PDFs and signatures...");

		final ByteArrayOutputStream baos = new ByteArrayOutputStream();
		final ZipOutputStream zos = new ZipOutputStream(baos);

		try (baos; zos) {
			workingStorageRepository.getDecryptedPDFsPathList().forEach(decryptedPDFAndP7Path -> {

				final Path pdf = decryptedPDFAndP7Path.pdf();
				final Path signature = decryptedPDFAndP7Path.p7();

				try (final InputStream fisPDF = Files.newInputStream(pdf, READ);
						final InputStream fisSignature = Files.newInputStream(signature, READ)) {

					final String pdfZipPath = PDF_DIRECTORY.resolve(pdf.getFileName()).toString();
					zos.putNextEntry(new ZipEntry(pdfZipPath.replace("\\", ZIP_PATH_SEPARATOR)));
					fisPDF.transferTo(zos);
					zos.closeEntry();

					final String signatureZipPath = SIGNATURE_DIRECTORY.resolve(signature.getFileName()).toString();
					zos.putNextEntry(new ZipEntry(signatureZipPath.replace("\\", ZIP_PATH_SEPARATOR)));
					fisSignature.transferTo(zos);
					zos.closeEntry();

				} catch (final IOException e) {
					LOGGER.error("Cannot create zip entry. [pdfZipPath: {}, signatureZipPath: {}]", pdf, signature);
					throw new UncheckedIOException(e);
				}
			});

		} catch (final IOException e) {
			LOGGER.error("Zipping failed.");
			throw new UncheckedIOException(e);
		}

		LOGGER.info("Created zip file with decrypted PDFs and signatures.");
		return new ImmutableByteArray(baos.toByteArray());
	}
}
