package dev.langchain4j.observation.convention;

import dev.langchain4j.Experimental;
import io.micrometer.common.docs.KeyName;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationConvention;
import io.micrometer.observation.docs.ObservationDocumentation;
import org.jspecify.annotations.Nullable;

/**
 * Documents the observation of one tool execution, following the OpenTelemetry GenAI {@code execute_tool} span.
 */
@Experimental
public enum ToolExecutionDocumentation implements ObservationDocumentation {
    INSTANCE {
        @Override
        public @Nullable Class<? extends ObservationConvention<? extends Observation.Context>> getDefaultConvention() {
            return DefaultToolExecutionConvention.class;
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
        TOOL_NAME {
            @Override
            public String asString() {
                return "gen_ai.tool.name";
            }
        },
        TOOL_TYPE {
            @Override
            public String asString() {
                return "gen_ai.tool.type";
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
        TOOL_CALL_ID {
            @Override
            public String asString() {
                return "gen_ai.tool.call.id";
            }
        },
        TOOL_DESCRIPTION {
            @Override
            public String asString() {
                return "gen_ai.tool.description";
            }
        },
        ERROR_TYPE {
            @Override
            public String asString() {
                return "error.type";
            }
        };
    }
}
