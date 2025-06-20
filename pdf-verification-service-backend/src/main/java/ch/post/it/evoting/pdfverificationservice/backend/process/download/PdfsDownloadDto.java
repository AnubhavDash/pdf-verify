/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.download;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

public record PdfsDownloadDto(String filename, String content) {
	public PdfsDownloadDto {
		checkNotNull(filename);
		checkNotNull(content);
		checkArgument(!filename.isBlank());
		checkArgument(!content.isBlank());
	}
}
