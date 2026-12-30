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

    /**
     * The tags of the {@code gen_ai.execute_tool.duration} timer, the same as the agentic module records.
     */
    public enum LowCardinalityValues implements KeyName {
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
        },
        /**
         * The class name of the exception, {@code _OTHER} when the error was sent to the LLM without one, and
         * {@code none} when the tool did not fail.
         */
        ERROR_TYPE {
            @Override
            public String asString() {
                return "error.type";
            }
        };
    }

    /**
     * Only added to the span, not to the timer, so that the timer always has the same tags.
     */
    public enum HighCardinalityValues implements KeyName {
        OPERATION_NAME {
            @Override
            public String asString() {
                return "gen_ai.operation.name";
            }
        },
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
        /**
         * Opt-in: only with {@link DefaultToolExecutionConvention#DefaultToolExecutionConvention(boolean, boolean)}.
         */
        TOOL_CALL_ARGUMENTS {
            @Override
            public String asString() {
                return "gen_ai.tool.call.arguments";
            }
        },
        /**
         * Opt-in: only with {@link DefaultToolExecutionConvention#DefaultToolExecutionConvention(boolean, boolean)}.
         */
        TOOL_CALL_RESULT {
            @Override
            public String asString() {
                return "gen_ai.tool.call.result";
            }
        };
    }
}
