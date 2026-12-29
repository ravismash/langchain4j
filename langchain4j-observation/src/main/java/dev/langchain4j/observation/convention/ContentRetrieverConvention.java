package dev.langchain4j.observation.convention;

import dev.langchain4j.Experimental;
import dev.langchain4j.observation.context.ContentRetrieverObservationContext;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationConvention;

@Experimental
public interface ContentRetrieverConvention extends ObservationConvention<ContentRetrieverObservationContext> {
    @Override
    default boolean supportsContext(Observation.Context context) {
        return context instanceof ContentRetrieverObservationContext;
    }
}
