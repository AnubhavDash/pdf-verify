/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.decryption;

import static ch.post.it.evoting.pdfverificationservice.backend.process.PdfException.errorType.ARCHIVE_CONTAINS_DIRECTORY;
import static ch.post.it.evoting.pdfverificationservice.backend.process.PdfException.errorType.ARCHIVE_IS_NOT_A_ZIP;
import static ch.post.it.evoting.pdfverificationservice.backend.process.PdfException.errorType.INVALID_PASSWORD;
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
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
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
import ch.post.it.evoting.pdfverificationservice.backend.process.PdfException;
import ch.post.it.evoting.pdfverificationservice.backend.process.WorkingStorageRepository;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.Phase;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.PhaseService;

@Service
public class DecryptionService {

	private static final Logger LOGGER = LoggerFactory.getLogger(DecryptionService.class);
	private final WorkingStorageRepository workingStorageRepository;
	private final PhaseService phaseService;
	private final StreamableSymmetricEncryptionDecryptionService symmetricEncryptionDecryptionService;
	private final ExecutorService executorService = Executors.newSingleThreadExecutor();
	private Progress decryptionProgress;
	private Future<?> decryptionTask;

	public DecryptionService(final WorkingStorageRepository workingStorageRepository, final PhaseService phaseService) {
		this.workingStorageRepository = workingStorageRepository;
		this.phaseService = phaseService;
		this.symmetricEncryptionDecryptionService = new StreamableSymmetricEncryptionDecryptionService(RandomFactory.createRandom(),
				Argon2Factory.createArgon2(
						Argon2Profile.STANDARD));
	}

	public Progress decrypt(final SafePasswordHolder password) {
		checkNotNull(password);
		checkArgument(password.length() > 0, "Password must not be empty.");

		if (decryptionTask == null) {
			decryptionProgress = new Progress();
			final SafePasswordHolder copy = password.copy();
			decryptionTask = executorService.submit(() -> {
				try (copy) {
					runDecryption(copy.get());
				}
			});
			return decryptionProgress;
		} else {
			if (decryptionTask.isDone()) {
				try {
					decryptionTask.get();
					decryptionProgress.markAsFinished();
					return decryptionProgress;
				} catch (InterruptedException e) {
					throw new RuntimeException(e);
				} catch (ExecutionException e) {
					throw (RuntimeException) e.getCause();
				} finally {
					decryptionProgress = null;
					decryptionTask = null;
				}
			} else {
				return decryptionProgress;
			}
		}
	}

	/**
	 * Runs the decryption process.
	 *
	 * @param password the password to decrypt the PDFs.
	 */
	@SuppressWarnings("java:S5042")
	private void runDecryption(final char[] password) {
		checkState(Phase.DECRYPTION.equals(phaseService.getSessionPhase()));

		final ImmutableList<Path> encryptedPdfsPathList = workingStorageRepository.getEncryptedPdfsPathList();
		decryptionProgress.setMaxItemsCount(encryptedPdfsPathList.size());

		encryptedPdfsPathList.forEach(sourcePath -> {
			final String fileName = sourcePath.getFileName().toString().replaceAll("^(.*)\\.zip\\.aes$", "$1");
			LOGGER.info("Decrypting pdf. [filename: {}]", fileName);

			try (final InputStream inputStream = Files.newInputStream(sourcePath)) {

				final InputStream decryptedStream = symmetricEncryptionDecryptionService.getStreamPlaintext(inputStream, password,
						ImmutableByteArray.EMPTY);

				try (final ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(decryptedStream.readAllBytes()))) {

					ZipEntry entry;
					while ((entry = zis.getNextEntry()) != null) {
						if (entry.isDirectory()) {
							LOGGER.error("The zip contains a directory. [directory: {}]", entry.getName());
							throw new PdfException(ARCHIVE_CONTAINS_DIRECTORY, entry.getName());
						}
						workingStorageRepository.saveDecryptedPdf(fileName, entry.getName(), zis);
						zis.closeEntry();
					}
				}

				// Update the progress
				decryptionProgress.increment();
				LOGGER.info("Pdf decrypted. [filename: {}]", fileName);

			} catch (final IOException e) {
				if (e.getCause() instanceof GeneralSecurityException) {
					LOGGER.error("The password is invalid. [filename: {}]", fileName);
					throw new PdfException(INVALID_PASSWORD, fileName, e);
				} else {
					LOGGER.error("An issue occurred during the decryption or during the decompression of the zip.");
					throw new UncheckedIOException(e);
				}
			}
		});

		final Set<String> encryptedFilesCount = encryptedPdfsPathList.stream()
				.map(path -> path.getFileName().toString().replaceAll("(.+?)\\.zip\\.aes$", "$1"))
				.collect(Collectors.toSet());

		final Set<String> decryptedFilesCount = workingStorageRepository.getDecryptedPdfsPathList().stream()
				.map(decryptedPdfAndP7Path -> decryptedPdfAndP7Path.pdf().getFileName().toString())
				.collect(Collectors.toSet());

		encryptedFilesCount.removeAll(decryptedFilesCount);
		if (!encryptedFilesCount.isEmpty()) {
			LOGGER.error("Those archives did not contain zip. [filename: {}]", encryptedFilesCount);
			throw new PdfException(ARCHIVE_IS_NOT_A_ZIP, String.join(", ", encryptedFilesCount));
		}

		LOGGER.info("All the pdfs have been successfully decrypted.");

		phaseService.setPhase(Phase.SIGNATURE_CHECK);
	}

	public Integer progress() {
		if (decryptionProgress == null) {
			return null;
		}
		return decryptionProgress.getProgress();
	}

	/**
	 * Handle the decryption progress.
	 */
	public static class Progress {

		private final AtomicInteger maxItemsCount = new AtomicInteger(0);
		private final AtomicInteger currentItemsCount = new AtomicInteger(0);
		private final AtomicBoolean isFinished = new AtomicBoolean(false);

		public void setMaxItemsCount(final int maxItemsCount) {
			this.maxItemsCount.set(maxItemsCount);
		}

		public void markAsFinished() {
			isFinished.set(true);
		}

		public boolean isFinished() {
			return isFinished.get();
		}

		public int getProgress() {
			if (maxItemsCount.get() > 0) {
				return (int) ((currentItemsCount.get() / (double) maxItemsCount.get()) * 100);
			}
			return 0;
		}

		public void increment() {
			currentItemsCount.incrementAndGet();
		}
	}
}
