package com.kobil.ssms.kernel.logic.tracing;

import java.util.*;
import java.util.stream.Collectors;

import javax.annotation.Nullable;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.concurrent.GuardedBy;
import javax.enterprise.context.RequestScoped;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import io.opencensus.trace.SpanId;
import io.opencensus.trace.Tracing;
import io.opencensus.trace.export.SpanData;
import io.opencensus.trace.export.SpanExporter;

/**
 * 
 * @author Tarana Desai
 *
 */
@RequestScoped
public class TraceTestHandler extends SpanExporter.Handler {

	private static final Logger logger = LogManager.getLogger(TraceTestHandler.class);

	private final Object monitor = new Object();

	private final long MAX_TIMEOUT_TO_WAIT_FOR_RESULT = 30 * 1000;
	private final long TIMEOUT_TO_WAIT_FOR_SPAN = 6 * 1000;

	@GuardedBy("monitor")
	private Map<SpanId, SpanContainer> spansById = new LinkedHashMap<>();

	private Map<String, SpanContainer> spansByName = new LinkedHashMap<>();

	@PostConstruct
	public void init() {
		// Firstly create and register the Trace Handler
		TestTraceManager.tweakExporterDelay();
		createAndRegister();
	}

	public void forceInit() {
		// this is used to force instantiation
	}

	@Override
	public void export(Collection<SpanData> spanDataList) {
		logger.info("export called");
		synchronized (monitor) {
			logger.info("in synchronized export");
			spanDataList.forEach(span -> {
				SpanContainer spanContainer = new SpanContainer(span);
				spansById.put(span.getContext().getSpanId(), spanContainer);
				logger.info("span.getName() " + span.getName());
				spansByName.put(span.getName(), spanContainer);
			});

			spansById.forEach((spanId, spanContainer) -> {
				SpanId parentSpanId =  spanContainer.getSpan().getParentSpanId();
				if (parentSpanId != null) {
					SpanContainer parentSpan = spansById.getOrDefault(parentSpanId, null);
					if (parentSpan != null) {
						parentSpan.getChildSpansSet().add(spanContainer);
						spanContainer.setParentSpan(parentSpan);
					}
				}
			});
			monitor.notifyAll();
		}
	}

	/**
	 * create and register custom trace exporter named {@link TraceTestHandler}.
	 * 
	 */
	private void createAndRegister() {
		Tracing.getExportComponent().getSpanExporter().registerHandler("SSMS-Testing", this);
		logger.info("Registered SSMS Test Trace Handler.");
	}

	@PreDestroy
	public void unregister() {
		Tracing.getExportComponent().getSpanExporter().unregisterHandler("SSMS-Testing");
		logger.info("Unregistered SSMS Test Trace Handler.");
	}

	/**
	 * Waits until we received numberOfSpans spans to export. Returns the list of
	 * exported {@link SpanData} objects, otherwise {@code null} if the current
	 * thread is interrupted.
	 *
	 * @param numberOfSpans the number of minimum spans to be collected.
	 * @return the list of exported {@link SpanData} objects, otherwise {@code null}
	 *         if the current thread is interrupted or timeout exceeded.
	 */
	@Nullable
	public List<SpanData> waitForExport(int numberOfSpans) {
		Collection<SpanContainer> spans = waitForExportContainers(numberOfSpans);
		return spans == null ? null : spans.stream().map(SpanContainer::getSpan).collect(Collectors.toList());
	}

	/**
	 * Waits until we received numberOfSpans spans to export. Returns the collection of
	 * exported {@link SpanContainer} objects, otherwise {@code null} if the current
	 * thread is interrupted.
	 *
	 * @param numberOfSpans the number of minimum spans to be collected.
	 * @return the list of exported {@link SpanContainer} objects, otherwise {@code null}
	 *         if the current thread is interrupted or or timeout exceeded.
	 */
	@Nullable
	private Collection<SpanContainer> waitForExportContainers(int numberOfSpans) {
		long startTime = System.currentTimeMillis();
		synchronized (monitor) {
			while (spansById.size() < numberOfSpans && startTime + MAX_TIMEOUT_TO_WAIT_FOR_RESULT > System.currentTimeMillis()) {
				try {
					monitor.wait(TIMEOUT_TO_WAIT_FOR_SPAN);
				} catch (InterruptedException e) {
					// Preserve the interruption status as per guidance.
					Thread.currentThread().interrupt();
					return null;
				}
			}

		}
		return spansById.values();
	}

	/**
	 * Waits until we received span with certain name to export. Returns the
	 * exported {@link SpanContainer} object, otherwise {@code null} if the current
	 * thread is interrupted.
	 *
	 * @param spanName the name span what we are waiting.
	 * @return the exported {@link SpanContainer} object, otherwise {@code null}
	 *         if the current thread is interrupted or timeout exceeded.
	 */
	@Nullable
	public SpanContainer waitForExportContainer(String spanName) {
		long startTime = System.currentTimeMillis();
		logger.info("waitForExportContainer for spanName=" + spanName);
		synchronized (monitor) {
			logger.info("in synchronized waitForExportContainer");
			while (!spansByName.containsKey(spanName) && startTime + MAX_TIMEOUT_TO_WAIT_FOR_RESULT > System.currentTimeMillis()) {
				try {
					logger.info("wait " + TIMEOUT_TO_WAIT_FOR_SPAN + " for spanName=" + spanName);
					monitor.wait(TIMEOUT_TO_WAIT_FOR_SPAN);
				} catch (InterruptedException e) {
					// Preserve the interruption status as per guidance.
					Thread.currentThread().interrupt();
					return null;
				}
			}

		}
		SpanContainer spc = spansByName.get(spanName);
		logger.info("spanByName for spanName=" + spanName + ":  " + (spc == null ? "<null>" : "found"));
		return spc; 
	}

	@Nullable
	public SpanContainer getSpanContainerBySpanName(String name) {
		return spansByName.getOrDefault(name, null);
	}

	@Nullable
	public SpanContainer getSpanContainerBySpanId(SpanId spanId) {
		return spansById.getOrDefault(spanId, null);
	}

	public Collection<SpanContainer> getSpanContainers() {
		return spansById.values();
	}

	public boolean isEmpty() {
		return spansById.isEmpty();
	}
}