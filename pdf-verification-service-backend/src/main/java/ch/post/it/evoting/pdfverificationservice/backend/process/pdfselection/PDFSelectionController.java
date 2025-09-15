/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.pdfselection;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap.toImmutableMap;
import static ch.post.it.evoting.pdfverificationservice.backend.process.FileNameValidation.validate;
import static ch.post.it.evoting.pdfverificationservice.backend.process.PDFException.ErrorType.NO_VALID_FILE_SELECTED;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartRequest;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.pdfverificationservice.backend.process.PDFException;
import ch.post.it.evoting.pdfverificationservice.backend.process.RouteConstants;

@RestController
@RequestMapping(RouteConstants.BASE_PATH + "/pdf")
public class PDFSelectionController {

	private final PDFSelectionService pdfSelectionService;

	public PDFSelectionController(final PDFSelectionService pdfSelectionService) {
		this.pdfSelectionService = pdfSelectionService;
	}

	@PostMapping(consumes = "multipart/form-data")
	public void importEncryptedPDFs(final MultipartRequest multipartRequest) {
		checkNotNull(multipartRequest);

		final ImmutableMap<String, byte[]> encryptedPDFs = multipartRequest.getFileMap().entrySet().stream()
				.filter(kv -> kv.getKey().endsWith(".aes"))
				.map(kv -> ImmutableMap.entry(validate(kv.getKey()), kv.getValue()))
				.collect(toImmutableMap(ImmutableMap.Entry::key, kv -> {
					try {
						return kv.value().getBytes();
					} catch (final IOException e) {
						throw new UncheckedIOException(e);
					}
				}));

		if (encryptedPDFs.isEmpty()) {
			throw new PDFException(NO_VALID_FILE_SELECTED);
		} else {
			pdfSelectionService.savePDFs(encryptedPDFs);
		}
	}
}
