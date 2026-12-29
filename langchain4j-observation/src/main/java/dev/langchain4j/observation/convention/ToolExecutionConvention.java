package dev.langchain4j.observation.convention;

import dev.langchain4j.Experimental;
import dev.langchain4j.observation.context.ToolExecutionObservationContext;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationConvention;

@Experimental
public interface ToolExecutionConvention extends ObservationConvention<ToolExecutionObservationContext> {
    @Override
    default boolean supportsContext(Observation.Context context) {
        return context instanceof ToolExecutionObservationContext;
    }
}
