package dev.langchain4j.observation.convention;

import static dev.langchain4j.observation.convention.ContentRetrieverDocumentation.HighCardinalityValues.ERROR_TYPE;
import static dev.langchain4j.observation.convention.ContentRetrieverDocumentation.HighCardinalityValues.QUERY_TEXT;
import static dev.langchain4j.observation.convention.ContentRetrieverDocumentation.HighCardinalityValues.RETRIEVED_CONTENTS;
import static dev.langchain4j.observation.convention.ContentRetrieverDocumentation.LowCardinalityValues.OPERATION_NAME;
import static dev.langchain4j.observation.convention.ContentRetrieverDocumentation.LowCardinalityValues.OUTCOME;

import dev.langchain4j.Experimental;
import dev.langchain4j.observation.context.ContentRetrieverObservationContext;
import dev.langchain4j.rag.content.retriever.listener.ContentRetrieverErrorContext;
import dev.langchain4j.rag.content.retriever.listener.ContentRetrieverResponseContext;
import dev.langchain4j.rag.query.Query;
import io.micrometer.common.KeyValue;
import io.micrometer.common.KeyValues;
import org.jspecify.annotations.Nullable;

/**
 * Names and tags a {@link dev.langchain4j.rag.content.retriever.ContentRetriever} call following the
 * <a href="https://github.com/open-telemetry/semantic-conventions-genai/blob/main/docs/gen-ai/registry/spans/gen_ai.retrieval.md">
 * OpenTelemetry GenAI retrieval span</a>.
 * <p>
 * The query text and the retrieved documents are opt-in attributes in the conventions, as they can hold sensitive
 * data. The query text is recorded as {@code gen_ai.retrieval.query.text} only when asked for with
 * {@link #DefaultContentRetrieverConvention(boolean)}, and the documents are not recorded.
 */
@Experimental
public class DefaultContentRetrieverConvention implements ContentRetrieverConvention {

    public static final String OPERATION_VALUE_RETRIEVAL = "retrieval";
    private static final String OUTCOME_SUCCESS = "SUCCESS";
    private static final String OUTCOME_ERROR = "ERROR";

    private final boolean includeQueryText;

    /**
     * Does not record the query text.
     */
    public DefaultContentRetrieverConvention() {
        this(false);
    }

    /**
     * @param includeQueryText whether to record the text of the query as {@code gen_ai.retrieval.query.text}
     */
    public DefaultContentRetrieverConvention(boolean includeQueryText) {
        this.includeQueryText = includeQueryText;
    }

    @Override
    public @Nullable String getName() {
        return "langchain4j.retrieval";
    }

    /**
     * The span name is the operation name, {@code retrieval}, as the conventions ask.
     */
    @Override
    public @Nullable String getContextualName(ContentRetrieverObservationContext context) {
        return OPERATION_VALUE_RETRIEVAL;
    }

    @Override
    public KeyValues getLowCardinalityKeyValues(ContentRetrieverObservationContext context) {
        return KeyValues.of(
                KeyValue.of(OPERATION_NAME, OPERATION_VALUE_RETRIEVAL),
                KeyValue.of(OUTCOME, hasError(context) ? OUTCOME_ERROR : OUTCOME_SUCCESS));
    }

    @Override
    public KeyValues getHighCardinalityKeyValues(ContentRetrieverObservationContext context) {
        KeyValues result = KeyValues.empty();
        Query query = context.getRequestContext().query();
        if (includeQueryText && query != null && query.text() != null) {
            result = result.and(KeyValue.of(QUERY_TEXT, query.text()));
        }
        ContentRetrieverResponseContext responseContext = context.getResponseContext();
        if (responseContext != null && responseContext.contents() != null) {
            result = result.and(KeyValue.of(
                    RETRIEVED_CONTENTS,
                    String.valueOf(responseContext.contents().size())));
        }
        if (hasError(context)) {
            result = result.and(KeyValue.of(
                    ERROR_TYPE, context.getErrorContext().error().getClass().getName()));
        }
        return result;
    }

    private static boolean hasError(ContentRetrieverObservationContext context) {
        ContentRetrieverErrorContext errorContext = context.getErrorContext();
        return errorContext != null && errorContext.error() != null;
    }
}
