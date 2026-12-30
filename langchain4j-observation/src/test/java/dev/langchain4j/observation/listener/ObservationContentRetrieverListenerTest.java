package dev.langchain4j.observation.listener;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.langchain4j.observation.convention.DefaultContentRetrieverConvention;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import io.micrometer.observation.Observation;
import io.micrometer.observation.tck.TestObservationRegistry;
import io.micrometer.observation.tck.TestObservationRegistryAssert;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class ObservationContentRetrieverListenerTest {

    private final TestObservationRegistry registry = TestObservationRegistry.create();

    @Test
    void should_record_a_retrieval_observation_per_call() {
        ContentRetriever retriever = ((ContentRetriever) query -> List.of(Content.from("a"), Content.from("b")))
                .addListener(new ObservationContentRetrieverListener(registry));

        retriever.retrieve(Query.from("capital of France?"));

        TestObservationRegistryAssert.assertThat(registry)
                .hasNumberOfObservationsEqualTo(1)
                .hasSingleObservationThat()
                .hasNameEqualTo("langchain4j.retrieval")
                .hasContextualNameEqualTo("retrieval")
                .hasBeenStarted()
                .hasBeenStopped()
                .hasLowCardinalityKeyValue("gen_ai.operation.name", "retrieval")
                .hasLowCardinalityKeyValue("outcome", "SUCCESS")
                .hasHighCardinalityKeyValue("langchain4j.retrieval.contents.count", "2")
                .doesNotHaveHighCardinalityKeyValueWithKey("error.type")
                .doesNotHaveError();
    }

    @Test
    void should_not_record_the_query_text() {
        ContentRetriever retriever =
                ((ContentRetriever) query -> List.of()).addListener(new ObservationContentRetrieverListener(registry));

        retriever.retrieve(Query.from("secret question"));

        TestObservationRegistryAssert.assertThat(registry)
                .hasSingleObservationThat()
                .doesNotHaveHighCardinalityKeyValueWithKey("gen_ai.retrieval.query.text")
                .hasHighCardinalityKeyValue("langchain4j.retrieval.contents.count", "0");
    }

    @Test
    void should_record_the_query_text_when_asked() {
        ContentRetriever retriever = ((ContentRetriever) query -> List.of())
                .addListener(
                        new ObservationContentRetrieverListener(registry, new DefaultContentRetrieverConvention(true)));

        retriever.retrieve(Query.from("capital of France?"));

        TestObservationRegistryAssert.assertThat(registry)
                .hasSingleObservationThat()
                .hasHighCardinalityKeyValue("gen_ai.retrieval.query.text", "capital of France?")
                .hasLowCardinalityKeyValue("outcome", "SUCCESS");
    }

    @Test
    void should_record_the_error_and_stop_the_observation_when_the_retriever_fails() {
        IllegalStateException failure = new IllegalStateException("store down");
        ContentRetriever retriever = ((ContentRetriever) query -> {
                    throw failure;
                })
                .addListener(new ObservationContentRetrieverListener(registry));

        assertThatThrownBy(() -> retriever.retrieve(Query.from("q"))).isSameAs(failure);

        TestObservationRegistryAssert.assertThat(registry)
                .hasSingleObservationThat()
                .hasBeenStopped()
                .hasError(failure)
                .hasLowCardinalityKeyValue("outcome", "ERROR")
                .hasHighCardinalityKeyValue("error.type", "java.lang.IllegalStateException");
        assertThat(registry.getCurrentObservation()).isNull();
    }

    @Test
    void should_make_the_observation_current_while_the_retriever_runs() {
        AtomicReference<Observation> seenByRetriever = new AtomicReference<>();
        ContentRetriever retriever = ((ContentRetriever) query -> {
                    seenByRetriever.set(registry.getCurrentObservation());
                    return List.of();
                })
                .addListener(new ObservationContentRetrieverListener(registry));

        Observation parent = Observation.start("parent", registry);
        try (Observation.Scope ignored = parent.openScope()) {
            retriever.retrieve(Query.from("q"));
            assertThat(registry.getCurrentObservation()).isSameAs(parent);
        } finally {
            parent.stop();
        }

        assertThat(seenByRetriever.get()).isNotNull().isNotSameAs(parent);
        assertThat(seenByRetriever.get().getContext().getParentObservation()).isSameAs(parent);
        assertThat(registry.getCurrentObservation()).isNull();
    }
}
