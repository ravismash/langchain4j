package dev.langchain4j.observation.context;

import dev.langchain4j.Experimental;
import dev.langchain4j.rag.content.retriever.listener.ContentRetrieverErrorContext;
import dev.langchain4j.rag.content.retriever.listener.ContentRetrieverRequestContext;
import dev.langchain4j.rag.content.retriever.listener.ContentRetrieverResponseContext;
import io.micrometer.observation.Observation;

/**
 * The {@link Observation.Context} of one call to a {@link dev.langchain4j.rag.content.retriever.ContentRetriever}.
 */
@Experimental
public class ContentRetrieverObservationContext extends Observation.Context {

    private final ContentRetrieverRequestContext requestContext;

    private ContentRetrieverResponseContext responseContext;

    private ContentRetrieverErrorContext errorContext;

    public ContentRetrieverObservationContext(ContentRetrieverRequestContext requestContext) {
        this.requestContext = requestContext;
    }

    public ContentRetrieverRequestContext getRequestContext() {
        return requestContext;
    }

    public ContentRetrieverResponseContext getResponseContext() {
        return responseContext;
    }

    public void setResponseContext(ContentRetrieverResponseContext responseContext) {
        this.responseContext = responseContext;
    }

    public ContentRetrieverErrorContext getErrorContext() {
        return errorContext;
    }

    public void setErrorContext(ContentRetrieverErrorContext errorContext) {
        this.errorContext = errorContext;
    }
}
