package dev.langchain4j.observation.listener;

import dev.langchain4j.Experimental;
import dev.langchain4j.observation.context.ContentRetrieverObservationContext;
import dev.langchain4j.observation.convention.ContentRetrieverConvention;
import dev.langchain4j.observation.convention.ContentRetrieverDocumentation;
import dev.langchain4j.observation.convention.DefaultContentRetrieverConvention;
import dev.langchain4j.rag.content.retriever.listener.ContentRetrieverErrorContext;
import dev.langchain4j.rag.content.retriever.listener.ContentRetrieverListener;
import dev.langchain4j.rag.content.retriever.listener.ContentRetrieverRequestContext;
import dev.langchain4j.rag.content.retriever.listener.ContentRetrieverResponseContext;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * Creates one observation (a {@code retrieval} span and a timer) for each call to a
 * {@link dev.langchain4j.rag.content.retriever.ContentRetriever}.
 * <p>
 * The observation is current while the retriever runs, so the spans of the embedding model or the store it calls
 * are its children.
 */
@Experimental
public class ObservationContentRetrieverListener implements ContentRetrieverListener {

    private static final String OBSERVATION_SCOPE_KEY = "micrometer.observation.scope";

    private final ObservationRegistry observationRegistry;
    private final @Nullable ContentRetrieverConvention customConvention;

    public ObservationContentRetrieverListener(ObservationRegistry observationRegistry) {
        this(observationRegistry, null);
    }

    public ObservationContentRetrieverListener(
            ObservationRegistry observationRegistry, @Nullable ContentRetrieverConvention customConvention) {
        this.observationRegistry = observationRegistry;
        this.customConvention = customConvention;
    }

    @Override
    public void onRequest(ContentRetrieverRequestContext requestContext) {
        Observation observation = ContentRetrieverDocumentation.INSTANCE.start(
                customConvention,
                new DefaultContentRetrieverConvention(),
                () -> new ContentRetrieverObservationContext(requestContext),
                observationRegistry);
        requestContext.attributes().put(OBSERVATION_SCOPE_KEY, observation.openScope());
    }

    @Override
    public void onResponse(ContentRetrieverResponseContext responseContext) {
        Observation.Scope scope = removeScope(responseContext.attributes());
        if (scope == null) {
            return;
        }
        Observation observation = scope.getCurrentObservation();
        try {
            if (observation.getContext() instanceof ContentRetrieverObservationContext context) {
                context.setResponseContext(responseContext);
            }
        } finally {
            scope.close();
            observation.stop();
        }
    }

    @Override
    public void onError(ContentRetrieverErrorContext errorContext) {
        Observation.Scope scope = removeScope(errorContext.attributes());
        if (scope == null) {
            return;
        }
        Observation observation = scope.getCurrentObservation();
        try {
            if (observation.getContext() instanceof ContentRetrieverObservationContext context) {
                context.setErrorContext(errorContext);
            }
            observation.error(errorContext.error());
        } finally {
            scope.close();
            observation.stop();
        }
    }

    private static Observation.@Nullable Scope removeScope(Map<Object, Object> attributes) {
        return attributes.remove(OBSERVATION_SCOPE_KEY) instanceof Observation.Scope scope ? scope : null;
    }
}
