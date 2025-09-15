/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process;

import static ch.post.it.evoting.pdfverificationservice.backend.process.FileNameValidation.validate;
import static ch.post.it.evoting.pdfverificationservice.backend.process.PDFException.ErrorType.ARCHIVE_CONTAINS_TOO_MANY_FILES;
import static ch.post.it.evoting.pdfverificationservice.backend.process.PDFException.ErrorType.ARCHIVE_WITH_SAME_NAME;
import static ch.post.it.evoting.pdfverificationservice.backend.process.PDFException.ErrorType.MISSING_P7;
import static ch.post.it.evoting.pdfverificationservice.backend.process.PDFException.ErrorType.MISSING_PDF;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;

@Repository
public class WorkingStorageRepository {
	private static final String PROPERTY_FILE = "session.properties";
	private static final String CERTIFICATE_FILE = "certificate.pem";
	private static final String ENCRYPTED_PDFS_DIRECTORY = "encrypted-pdfs";
	private static final String DECRYPTED_PDFS_DIRECTORY = "decrypted-pdfs";

	private final FileRepository fileRepository;
	private final ObjectMapper mapper;

	public WorkingStorageRepository(final FileRepository fileRepository, final ObjectMapper mapper) {
		this.fileRepository = fileRepository;
		this.mapper = mapper;
	}

	public void createNewStorage() {
		fileRepository.createDirectory(Path.of(ENCRYPTED_PDFS_DIRECTORY));
		fileRepository.createDirectory(Path.of(DECRYPTED_PDFS_DIRECTORY));
	}

	public void deleteStorage() {
		fileRepository.removeDirectory(Path.of(ENCRYPTED_PDFS_DIRECTORY));
		fileRepository.removeDirectory(Path.of(DECRYPTED_PDFS_DIRECTORY));
		fileRepository.removeDirectory(Path.of(CERTIFICATE_FILE));
		fileRepository.removeDirectory(Path.of(PROPERTY_FILE));
	}

	public void putGlobalStorageKey(final String key, final String value) {
		checkNotNull(key);
		checkNotNull(value);

		final Map<String, String> map = new HashMap<>(readGlobalMap().asMap());
		map.put(key, value);
		writeGlobalMap(ImmutableMap.from(map));
	}

	public String getGlobalStorageKey(final String key) {
		checkNotNull(key);
		checkArgument(key.matches("^\\w+$"), "The key must only contain letters, numbers and underscore.");
		return readGlobalMap().get(key);
	}

	private ImmutableMap<String, String> readGlobalMap() {
		final Path propertyFile = Path.of(PROPERTY_FILE);

		return fileRepository.readFile(propertyFile)
				.map(ImmutableByteArray::elements)
				.map(bytes -> new String(bytes, StandardCharsets.UTF_8))
				.map(s -> {
					try {
						return mapper.readValue(s, new TypeReference<ImmutableMap<String, String>>() {
						});
					} catch (final JsonProcessingException e) {
						throw new UncheckedIOException(e);
					}
				})
				.orElse(ImmutableMap.emptyMap());
	}

	private void writeGlobalMap(final ImmutableMap<String, String> map) {
		final Path propertyFile = Path.of(PROPERTY_FILE);
		try {
			fileRepository.writeFile(propertyFile, new ImmutableByteArray(mapper.writeValueAsBytes(map)));
		} catch (final JsonProcessingException e) {
			throw new UncheckedIOException(e);
		}
	}

	public void saveCertificate(final ImmutableByteArray value) {
		checkNotNull(value);
		fileRepository.writeFile(Path.of(CERTIFICATE_FILE), value);
	}

	public ImmutableByteArray loadCertificate() {
		return fileRepository.readFile(Path.of(CERTIFICATE_FILE)).orElseThrow();
	}

	public void saveEncryptedPDF(final String fileName, final ImmutableByteArray fileContent) {
		checkNotNull(fileName);
		checkArgument(!fileName.isEmpty());
		checkNotNull(fileContent);

		final String validatedFileName = validate(fileName);

		fileRepository.writeFile(Path.of(ENCRYPTED_PDFS_DIRECTORY).resolve(validatedFileName), fileContent);
	}

	public void saveDecryptedPDF(final String zipName, final String fileName, final InputStream fileContent) {
		checkNotNull(zipName);
		checkArgument(!zipName.isEmpty());
		checkNotNull(fileName);
		checkArgument(!fileName.isEmpty());
		checkNotNull(fileContent);

		final String validatedZipName = validate(zipName);
		final String validatedFileName = validate(fileName);

		final Path zipDirectory = Path.of(DECRYPTED_PDFS_DIRECTORY).resolve(validatedZipName);
		if (Files.exists(zipDirectory.getParent())) {
			throw new PDFException(ARCHIVE_WITH_SAME_NAME, validatedZipName);
		}
		fileRepository.createDirectory(zipDirectory);
		fileRepository.writeFile(zipDirectory.resolve(validatedFileName), fileContent);
	}

	public ImmutableList<Path> getEncryptedPDFsPathList() {
		return fileRepository.listFiles(Path.of(ENCRYPTED_PDFS_DIRECTORY)).stream()
				.filter(Files::isRegularFile)
				.collect(ImmutableList.toImmutableList());
	}

	public ImmutableList<DecryptedPDFAndP7Path> getDecryptedPDFsPathList() {
		return fileRepository.listFiles(Path.of(DECRYPTED_PDFS_DIRECTORY)).stream()
				.filter(Files::isDirectory)
				.map(dir -> {
					final ImmutableList<Path> paths = fileRepository.listFiles(Path.of(DECRYPTED_PDFS_DIRECTORY).resolve(dir.getFileName()));
					if (paths.size() > 2) {
						throw new PDFException(ARCHIVE_CONTAINS_TOO_MANY_FILES, dir.getFileName().toString());
					}
					final Path pdf = paths.stream().filter(path -> path.getFileName().toString().endsWith(".pdf")).findFirst().orElseThrow(
							() -> new PDFException(MISSING_PDF, dir.getFileName().toString()));
					final Path p7 = paths.stream().filter(path -> path.getFileName().toString().endsWith(".p7")).findFirst().orElseThrow(
							() -> new PDFException(MISSING_P7, dir.getFileName().toString()));
					return new DecryptedPDFAndP7Path(pdf, p7);
				})
				.collect(ImmutableList.toImmutableList());
	}

	public record DecryptedPDFAndP7Path(Path pdf, Path p7) {
		public DecryptedPDFAndP7Path {
			checkNotNull(pdf);
			checkNotNull(p7);
		}
	}
}
