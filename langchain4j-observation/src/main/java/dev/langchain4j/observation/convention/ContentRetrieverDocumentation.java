package dev.langchain4j.observation.convention;

import dev.langchain4j.Experimental;
import io.micrometer.common.docs.KeyName;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationConvention;
import io.micrometer.observation.docs.ObservationDocumentation;
import org.jspecify.annotations.Nullable;

/**
 * Documents the observation of one {@link dev.langchain4j.rag.content.retriever.ContentRetriever} call,
 * following the OpenTelemetry GenAI {@code retrieval} span.
 */
@Experimental
public enum ContentRetrieverDocumentation implements ObservationDocumentation {
    INSTANCE {
        @Override
        public @Nullable Class<? extends ObservationConvention<? extends Observation.Context>> getDefaultConvention() {
            return DefaultContentRetrieverConvention.class;
        }

        @Override
        public KeyName[] getLowCardinalityKeyNames() {
            return LowCardinalityValues.values();
        }

        @Override
        public KeyName[] getHighCardinalityKeyNames() {
            return HighCardinalityValues.values();
        }
    };

    public enum LowCardinalityValues implements KeyName {
        OPERATION_NAME {
            @Override
            public String asString() {
                return "gen_ai.operation.name";
            }
        },
        OUTCOME {
            @Override
            public String asString() {
                return "outcome";
            }
        };
    }

    /**
     * Only added to the span, not to the timer, so that the timer always has the same tags.
     */
    public enum HighCardinalityValues implements KeyName {
        ERROR_TYPE {
            @Override
            public String asString() {
                return "error.type";
            }
        },
        RETRIEVED_CONTENTS {
            @Override
            public String asString() {
                return "langchain4j.retrieval.contents.count";
            }
        },
        /**
         * Opt-in: only with {@link DefaultContentRetrieverConvention#DefaultContentRetrieverConvention(boolean)}.
         */
        QUERY_TEXT {
            @Override
            public String asString() {
                return "gen_ai.retrieval.query.text";
            }
        };
    }
}
