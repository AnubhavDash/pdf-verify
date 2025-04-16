/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.decryption;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2Factory;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2Profile;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.channelsecurity.StreamableSymmetricEncryptionDecryptionService;
import ch.post.it.evoting.pdfverificationservice.backend.process.WorkingStorageRepository;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.Phase;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.PhaseService;

@Service
public class DecryptionService {

	private static final Logger LOGGER = LoggerFactory.getLogger(DecryptionService.class);
	private final WorkingStorageRepository workingStorageRepository;
	private final PhaseService phaseService;
	private final StreamableSymmetricEncryptionDecryptionService symmetricEncryptionDecryptionService;

	public DecryptionService(final WorkingStorageRepository workingStorageRepository, final PhaseService phaseService) {
		this.workingStorageRepository = workingStorageRepository;
		this.phaseService = phaseService;
		this.symmetricEncryptionDecryptionService = new StreamableSymmetricEncryptionDecryptionService(RandomFactory.createRandom(),
				Argon2Factory.createArgon2(
						Argon2Profile.STANDARD));
	}

	public void decrypt(final String password) {
		checkState(Phase.DECRYPTION.equals(phaseService.getSessionPhase()));
		checkNotNull(password);
		checkArgument(!password.isEmpty(), "Password must not be empty.");

		workingStorageRepository.getEncryptedPdfsPathList().forEach(sourcePath -> {
			final String fileName = sourcePath.getFileName().toString().replaceAll("(.+?)\\.zip\\.aes$", "$1");
			LOGGER.info("Decrypting pdf. [filename: {}]", fileName);

			try (final InputStream inputStream = Files.newInputStream(sourcePath)) {

				final InputStream decryptedStream = symmetricEncryptionDecryptionService.getStreamPlaintext(inputStream, password.toCharArray(),
						ImmutableByteArray.EMPTY);

				try (final ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(decryptedStream.readAllBytes()))) {

					ZipEntry entry;
					while ((entry = zis.getNextEntry()) != null) {
						if (!entry.isDirectory()) {
							workingStorageRepository.saveDecryptedPdf(fileName, entry.getName(), zis);
						}
						zis.closeEntry();
					}
				}

				LOGGER.info("Pdf decrypted. [filename: {}]", fileName);
			} catch (final IOException e) {
				LOGGER.error("An issue occurred during the decryption or during the decompression of the zip.");
				throw new UncheckedIOException(e);
			}
		});
		LOGGER.info("All the pdfs have been successfully decrypted.");

		phaseService.setPhase(Phase.SIGNATURE_CHECK);
	}
}
