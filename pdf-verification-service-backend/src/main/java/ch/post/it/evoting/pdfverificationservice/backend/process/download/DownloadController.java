/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.download;

import java.util.Base64;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils;
import ch.post.it.evoting.pdfverificationservice.backend.process.RouteConstants;

@RestController
@RequestMapping(RouteConstants.BASE_PATH + "/download")
public class DownloadController {

	private static final String DECRYPTED_PDF_ZIP_NAME_FORMAT = "decrypted_pdf_%s.zip";

	private final DownloadService downloadService;

	public DownloadController(final DownloadService downloadService) {
		this.downloadService = downloadService;
	}

	private static final Logger LOGGER = LoggerFactory.getLogger(DownloadController.class);

	@GetMapping(produces = "application/json")
	public PDFsDownloadDto download() {
		final String decryptedPdfZipFilename = String.format(DECRYPTED_PDF_ZIP_NAME_FORMAT, LocalDateTimeUtils.format(LocalDateTimeUtils.now()));
		LOGGER.info("Downloaded decrypted PDFs. [filename: {}]", decryptedPdfZipFilename);
		return new PDFsDownloadDto(
				decryptedPdfZipFilename,
				new String(Base64.getEncoder().encode(downloadService.download().elements()))
		);
	}
}
