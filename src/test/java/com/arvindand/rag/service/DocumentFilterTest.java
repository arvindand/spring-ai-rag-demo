package com.arvindand.rag.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.arvindand.rag.controller.DocumentController;
import com.arvindand.rag.controller.GlobalExceptionHandler;
import com.arvindand.rag.tools.DocumentTools;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** Verifies document ids are validated and filters are typed, never string-interpolated. */
class DocumentFilterTest {

  private final RecordingStore store = new RecordingStore();
  private final DocumentService service = new DocumentService(store);
  private final MockMvc mvc =
      MockMvcBuilders.standaloneSetup(new DocumentController(service))
          .setControllerAdvice(new GlobalExceptionHandler())
          .build();

  @ParameterizedTest
  @ValueSource(
      strings = {
        "not-a-uuid",
        "x' || document_id != 'y",
        "1-1-1-1-1",
        "123E4567-E89B-12D3-A456-426614174000",
        "123e4567-e89b-12d3-a456-426614174000 ",
        "123e4567e89b12d3a456426614174000"
      })
  void invalidIdsAreRejectedWith400AndNeverReachTheStore(String id) throws Exception {
    mvc.perform(delete("/api/v2/documents/{id}", id)).andExpect(status().isBadRequest());
    assertThat(store.deleteFilters).isEmpty();
  }

  @Test
  void validIdDeletesWithTypedEqualityFilter() throws Exception {
    String id = UUID.randomUUID().toString();

    mvc.perform(delete("/api/v2/documents/{id}", id)).andExpect(status().isOk());

    assertThat(store.deleteFilters)
        .containsExactly(new FilterExpressionBuilder().eq("document_id", id).build());
  }

  @Test
  void filenamesWithQuotesAreKeptVerbatimAsFilterValues() {
    String name = "O'Brien \"report\" == 'x'.pdf";

    new DocumentTools(store).summarizeDocument(name);

    assertThat(store.lastSearch.getFilterExpression())
        .isEqualTo(new FilterExpressionBuilder().eq("source", name).build());
  }

  private static class RecordingStore implements VectorStore {
    final List<Filter.Expression> deleteFilters = new ArrayList<>();
    SearchRequest lastSearch;

    @Override
    public void add(List<Document> documents) {}

    @Override
    public void delete(List<String> ids) {}

    @Override
    public void delete(Filter.Expression expression) {
      deleteFilters.add(expression);
    }

    @Override
    public List<Document> similaritySearch(SearchRequest request) {
      lastSearch = request;
      return List.of();
    }
  }
}
