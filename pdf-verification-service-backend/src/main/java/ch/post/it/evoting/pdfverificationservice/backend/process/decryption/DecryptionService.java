/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.decryption;

import static ch.post.it.evoting.pdfverificationservice.backend.process.PDFException.ErrorType.ARCHIVE_CONTAINS_DIRECTORY;
import static ch.post.it.evoting.pdfverificationservice.backend.process.PDFException.ErrorType.ARCHIVE_IS_NOT_A_ZIP;
import static ch.post.it.evoting.pdfverificationservice.backend.process.PDFException.ErrorType.INVALID_PASSWORD;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2Factory;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2Profile;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.common.SafePasswordHolder;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity.StreamableSymmetricEncryptionDecryptionService;
import ch.post.it.evoting.pdfverificationservice.backend.process.PDFException;
import ch.post.it.evoting.pdfverificationservice.backend.process.WorkingStorageRepository;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.Phase;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.PhaseService;

@Service
public class DecryptionService {

	private static final Logger LOGGER = LoggerFactory.getLogger(DecryptionService.class);
	private static final String FILENAME_ZIP_AES_REGEX = "^(.*)\\.zip\\.aes$";

	private final WorkingStorageRepository workingStorageRepository;
	private final PhaseService phaseService;
	private final StreamableSymmetricEncryptionDecryptionService symmetricEncryptionDecryptionService;
	private final ExecutorService executorService;

	private DecryptionProgress decryptionProgress;
	private Future<?> decryptionTask;

	public DecryptionService(final WorkingStorageRepository workingStorageRepository, final PhaseService phaseService) {
		this.workingStorageRepository = workingStorageRepository;
		this.phaseService = phaseService;
		this.symmetricEncryptionDecryptionService = new StreamableSymmetricEncryptionDecryptionService(RandomFactory.createRandom(),
				Argon2Factory.createArgon2(
						Argon2Profile.STANDARD));
		this.executorService = Executors.newSingleThreadExecutor();
	}

	public DecryptionProgress decrypt(final SafePasswordHolder password) {
		checkState(Phase.DECRYPTION.equals(phaseService.getSessionPhase()));
		checkNotNull(password);
		checkArgument(password.length() > 0, "Password must not be empty.");

		if (Objects.isNull(decryptionTask)) {
			decryptionProgress = new DecryptionProgress();
			final SafePasswordHolder copy = password.copy();
			decryptionTask = executorService.submit(() -> {
				try (copy) {
					runDecryption(copy.get());
				}
			});
		} else {
			if (decryptionTask.isDone()) {
				try {
					decryptionTask.get();
					decryptionProgress.markAsFinished();
					phaseService.setPhase(Phase.SIGNATURE_CHECK);
					return decryptionProgress;
				} catch (final InterruptedException e) {
					Thread.currentThread().interrupt();
					throw new IllegalStateException("The thread waiting for the decryption task was interrupted.", e);
				} catch (final ExecutionException e) {
					throw (RuntimeException) e.getCause();
				} finally {
					decryptionProgress = null;
					decryptionTask = null;
				}
			}
		}
		return decryptionProgress;
	}

	/**
	 * Runs the decryption process.
	 *
	 * @param password the password to decrypt the PDFs.
	 */
	@SuppressWarnings("java:S5042")
	private void runDecryption(final char[] password) {

		final ImmutableList<Path> encryptedPDFsPathList = workingStorageRepository.getEncryptedPDFsPathList();
		decryptionProgress.setMaxItemsCount(encryptedPDFsPathList.size());

		encryptedPDFsPathList.forEach(sourcePath -> {
			final String filename = sourcePath.getFileName().toString().replaceAll(FILENAME_ZIP_AES_REGEX, "$1");
			LOGGER.debug("Decrypting PDF... [filename: {}]", filename);

			try (final InputStream inputStream = Files.newInputStream(sourcePath)) {

				final InputStream decryptedStream = symmetricEncryptionDecryptionService.getStreamPlaintext(inputStream, password,
						ImmutableByteArray.EMPTY);

				try (final ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(decryptedStream.readAllBytes()))) {

					ZipEntry entry;
					while ((entry = zis.getNextEntry()) != null) {
						if (entry.isDirectory()) {
							LOGGER.error("The zip contains a directory. [directory: {}]", entry.getName());
							throw new PDFException(ARCHIVE_CONTAINS_DIRECTORY, entry.getName());
						}
						workingStorageRepository.saveDecryptedPDF(filename, entry.getName(), zis);
						zis.closeEntry();
					}
				}

				// Update the progress
				decryptionProgress.increment();
				LOGGER.info("PDF decrypted. [filename: {}]", filename);

			} catch (final IOException e) {
				if (e.getCause() instanceof GeneralSecurityException) {
					LOGGER.error("The password is invalid. [filename: {}]", filename);
					throw new PDFException(INVALID_PASSWORD, filename, e);
				} else {
					LOGGER.error("An issue occurred during the decryption or during the decompression of the zip.");
					throw new UncheckedIOException(e);
				}
			}
		});

		validateDecryptedFilesCount(encryptedPDFsPathList);

		LOGGER.info("All the PDFs have been successfully decrypted.");
	}

	private void validateDecryptedFilesCount(final ImmutableList<Path> encryptedPDFsPathList) {
		final Set<String> encryptedFilesCount = encryptedPDFsPathList.stream()
				.map(path -> path.getFileName().toString().replaceAll(FILENAME_ZIP_AES_REGEX, "$1"))
				.collect(Collectors.toSet());

		final Set<String> decryptedFilesCount = workingStorageRepository.getDecryptedPDFsPathList().stream()
				.map(decryptedPDFAndP7Path -> decryptedPDFAndP7Path.pdf().getFileName().toString())
				.collect(Collectors.toSet());

		encryptedFilesCount.removeAll(decryptedFilesCount);
		if (!encryptedFilesCount.isEmpty()) {
			final String encryptedFilesCountFormatted = String.join(", ", encryptedFilesCount);
			LOGGER.error("These files are not zip files. [filenames: {}]", encryptedFilesCountFormatted);
			throw new PDFException(ARCHIVE_IS_NOT_A_ZIP, encryptedFilesCountFormatted);
		}
	}
}
