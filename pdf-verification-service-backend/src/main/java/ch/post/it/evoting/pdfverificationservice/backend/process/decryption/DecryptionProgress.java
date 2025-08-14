/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.decryption;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Handle the decryption progress.
 */
public class DecryptionProgress {

	private final AtomicInteger maxItemsCount;
	private final AtomicInteger currentItemsCount;
	private final AtomicBoolean isFinished;

	public DecryptionProgress() {
		this.maxItemsCount = new AtomicInteger(0);
		this.currentItemsCount = new AtomicInteger(0);
		this.isFinished = new AtomicBoolean(false);
	}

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