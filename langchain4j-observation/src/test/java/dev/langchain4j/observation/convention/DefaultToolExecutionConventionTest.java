package dev.langchain4j.observation.convention;

import static org.assertj.core.api.Assertions.assertThat;

import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.observation.context.ToolExecutionObservationContext;
import io.micrometer.common.KeyValue;
import io.micrometer.common.KeyValues;
import org.junit.jupiter.api.Test;

class DefaultToolExecutionConventionTest {

    private final DefaultToolExecutionConvention convention = new DefaultToolExecutionConvention();

    @Test
    void should_name_the_span_after_the_operation_and_the_tool() {
        ToolExecutionObservationContext context = context("call_1", "getWeather", "Gets the weather");

        assertThat(convention.getName()).isEqualTo("langchain4j.tool.execution");
        assertThat(convention.getContextualName(context)).isEqualTo("execute_tool getWeather");
    }

    @Test
    void should_add_genai_tool_attributes() {
        ToolExecutionObservationContext context = context("call_1", "getWeather", "Gets the weather");

        assertThat(convention.getLowCardinalityKeyValues(context))
                .containsExactlyInAnyOrder(
                        KeyValue.of("gen_ai.operation.name", "execute_tool"),
                        KeyValue.of("gen_ai.tool.name", "getWeather"),
                        KeyValue.of("gen_ai.tool.type", "function"),
                        KeyValue.of("outcome", "SUCCESS"));
        assertThat(convention.getHighCardinalityKeyValues(context))
                .containsExactlyInAnyOrder(
                        KeyValue.of("gen_ai.tool.call.id", "call_1"),
                        KeyValue.of("gen_ai.tool.description", "Gets the weather"));
    }

    @Test
    void should_keep_the_same_timer_tags_on_error() {
        ToolExecutionObservationContext ok = context("call_1", "getWeather", null);
        ToolExecutionObservationContext failed = context("call_2", "getWeather", null);
        failed.setToolError(new IllegalArgumentException("bad city"));

        assertThat(keys(convention.getLowCardinalityKeyValues(failed)))
                .isEqualTo(keys(convention.getLowCardinalityKeyValues(ok)));
        assertThat(convention.getLowCardinalityKeyValues(failed)).contains(KeyValue.of("outcome", "ERROR"));
        assertThat(convention.getHighCardinalityKeyValues(failed))
                .contains(KeyValue.of("error.type", "java.lang.IllegalArgumentException"));
    }

    @Test
    void should_use_other_as_error_type_when_the_error_was_sent_to_the_llm() {
        ToolExecutionObservationContext context = context("call_1", "getWeather", null);
        context.setFailed(true);

        assertThat(convention.getHighCardinalityKeyValues(context)).contains(KeyValue.of("error.type", "_OTHER"));
    }

    @Test
    void should_skip_missing_call_id_and_description() {
        ToolExecutionObservationContext context = context(null, "getWeather", " ");

        assertThat(convention.getHighCardinalityKeyValues(context)).isEmpty();
    }

    private static ToolExecutionObservationContext context(String id, String name, String description) {
        ToolExecutionRequest request =
                ToolExecutionRequest.builder().id(id).name(name).arguments("{}").build();
        return new ToolExecutionObservationContext(request, description);
    }

    private static java.util.List<String> keys(KeyValues keyValues) {
        return keyValues.stream().map(KeyValue::getKey).sorted().toList();
    }
}
