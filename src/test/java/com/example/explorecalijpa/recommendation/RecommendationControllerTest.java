package com.example.explorecalijpa.recommendation;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.explorecalijpa.business.TourPackageService;
import com.example.explorecalijpa.business.TourService;

@WebMvcTest(RecommendationController.class)
public class RecommendationControllerTest {

  private static final List<TourRecommendation> RECOMMENDATIONS = List.of(
      new TourRecommendation(42, "Sunset Kayak Adventure", 4.9, 152L),
      new TourRecommendation(7, "Redwood Hike", 4.8, 87L));

  @Autowired
  private MockMvc mockMvc;

  @MockBean
  private RecommendationService service;

  // The main application class field-injects these services on startup.
  @MockBean
  private TourPackageService tourPackageService;

  @MockBean
  private TourService tourService;

  @Test
  void topReturnsRecommendations() throws Exception {
    when(service.recommendTopN(5)).thenReturn(RECOMMENDATIONS);

    mockMvc.perform(get("/recommendations/top/5"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].tourId").value(42))
        .andExpect(jsonPath("$[0].title").value("Sunset Kayak Adventure"))
        .andExpect(jsonPath("$[0].averageScore").value(4.9))
        .andExpect(jsonPath("$[0].reviewCount").value(152))
        .andExpect(jsonPath("$[1].tourId").value(7));

    verify(service).recommendTopN(5);
  }

  @Test
  void topRejectsLimitBelowOne() throws Exception {
    mockMvc.perform(get("/recommendations/top/0"))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(service);
  }

  @Test
  void topRejectsLimitAboveOneHundred() throws Exception {
    mockMvc.perform(get("/recommendations/top/101"))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(service);
  }

  @Test
  void topReturnsEmptyArrayWhenNoRatingsExist() throws Exception {
    when(service.recommendTopN(5)).thenReturn(List.of());

    mockMvc.perform(get("/recommendations/top/5"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(0));

    verify(service).recommendTopN(5);
  }

  @Test
  void customerReturnsRecommendations() throws Exception {
    when(service.recommendForCustomer(123, 5)).thenReturn(RECOMMENDATIONS);

    mockMvc.perform(get("/recommendations/customer/123").param("limit", "5"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].tourId").value(42))
        .andExpect(jsonPath("$[0].title").value("Sunset Kayak Adventure"))
        .andExpect(jsonPath("$[0].averageScore").value(4.9))
        .andExpect(jsonPath("$[0].reviewCount").value(152));

    verify(service).recommendForCustomer(123, 5);
  }

  @Test
  void customerUsesDefaultLimitOfFive() throws Exception {
    when(service.recommendForCustomer(123, 5)).thenReturn(List.of());

    mockMvc.perform(get("/recommendations/customer/123"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(0));

    verify(service).recommendForCustomer(123, 5);
  }

  @Test
  void customerRejectsInvalidCustomerId() throws Exception {
    mockMvc.perform(get("/recommendations/customer/0"))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(service);
  }

  @Test
  void customerRejectsInvalidLimit() throws Exception {
    mockMvc.perform(get("/recommendations/customer/123").param("limit", "0"))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(service);
  }

  @Test
  void customerRejectsLimitAboveOneHundred() throws Exception {
    mockMvc.perform(get("/recommendations/customer/123").param("limit", "101"))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(service);
  }

  @Test
  void clearCacheReturnsNoContent() throws Exception {
    mockMvc.perform(delete("/recommendations/cache"))
        .andExpect(status().isNoContent());

    verify(service).evictAll();
  }
}
