package com.kobil.ssms.kernel.logic.tracing;

import java.util.*;

import io.opencensus.trace.export.SpanData;
import org.jetbrains.annotations.NotNull;

public class SpanContainer implements Comparable<SpanContainer>{
    private SpanData span;
    private final Set<SpanContainer> childSpans = new HashSet<>();
    private SpanContainer parentSpan;

    public SpanContainer(SpanData span) {
        this.span = span;
    }

    public SpanData getSpan() {
        return span;
    }

    public void setSpan(SpanData span) {
        this.span = span;
    }

    public SpanContainer getParentSpan() {
        return parentSpan;
    }

    public void setParentSpan(SpanContainer parentSpan) {
        this.parentSpan = parentSpan;
    }

    public List<SpanContainer> getChildSpans() {
        List<SpanContainer> children = new ArrayList<>(childSpans);
        Collections.sort(children);
        return children;
    }

    public Set<SpanContainer> getChildSpansSet() {
        return childSpans;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        SpanContainer that = (SpanContainer) o;
        return Objects.equals(getSpan().getContext().getSpanId(), that.getSpan().getContext().getSpanId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getSpan().getContext().getSpanId());
    }

    @Override
    public int compareTo(@NotNull SpanContainer o) {
        return this.getSpan().getStartTimestamp().compareTo(o.getSpan().getStartTimestamp());
    }
}
