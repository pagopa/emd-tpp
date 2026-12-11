package it.gov.pagopa.tpp.controller;

import it.gov.pagopa.common.web.exception.ClientExceptionWithBody;
import it.gov.pagopa.common.web.exception.ErrorManager;
import it.gov.pagopa.common.web.exception.ServiceExceptionHandler;
import it.gov.pagopa.common.web.exception.ValidationExceptionHandler;
import it.gov.pagopa.tpp.configuration.ExceptionMap;
import it.gov.pagopa.tpp.dto.NetworkResponseDTO;
import it.gov.pagopa.tpp.dto.RecipientIdOnWhitelistDTO;
import it.gov.pagopa.tpp.dto.TokenSectionDTO;
import it.gov.pagopa.tpp.dto.TppConnectionResponseDTO;
import it.gov.pagopa.tpp.dto.TppDTO;
import it.gov.pagopa.tpp.dto.TppDTOPatch;
import it.gov.pagopa.tpp.dto.TppDTOWithoutTokenSection;
import it.gov.pagopa.tpp.dto.TppBatchItemDTO;
import it.gov.pagopa.tpp.dto.TppBatchRequestDTO;
import it.gov.pagopa.tpp.dto.TppBatchResponseDTO;
import it.gov.pagopa.tpp.dto.TppIdList;
import it.gov.pagopa.tpp.dto.TppSearchResponseDTO;
import it.gov.pagopa.tpp.dto.TppUpdateIsPaymentEnabled;
import it.gov.pagopa.tpp.service.TppServiceImpl;
import java.util.Map;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.List;

import static it.gov.pagopa.tpp.utils.TestUtils.*;
import static org.mockito.ArgumentMatchers.*;
import static org.assertj.core.api.Assertions.assertThat;

@WebFluxTest(TppControllerImpl.class)
@ContextConfiguration(classes = {
    TppControllerImpl.class, 
    ServiceExceptionHandler.class, 
    ErrorManager.class,
    ValidationExceptionHandler.class
})
class TppControllerTest {

    @MockitoBean
    private TppServiceImpl tppService;

    @Autowired
    private WebTestClient webClient;

    @MockitoBean
    private ExceptionMap exceptionMap;

    @Test
    void updateTppDetails_Ok() {
        TppDTOWithoutTokenSection tppDto = getMockTppDtoWithoutTokenSection();

        Mockito.when(tppService.updateTppDetails(tppDto))
            .thenReturn(Mono.just(tppDto));

        webClient.put()
            .uri("/emd/tpp/update")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(tppDto)
            .exchange()
            .expectStatus().isOk()
            .expectBody(TppDTOWithoutTokenSection.class)
            .consumeWith(response -> {
                TppDTOWithoutTokenSection resultResponse = response.getResponseBody();
                Assertions.assertNotNull(resultResponse);
                Assertions.assertEquals(tppDto, resultResponse);
            });
    }

    @Test
    void patchTppDetails_Ok() {
        TppDTOPatch patch = getMockTppDtoPatch();
        TppDTOWithoutTokenSection expectedResponse = getMockTppDtoWithoutTokenSection();

        Mockito.when(tppService.patchTppDetails("tppId", patch))
            .thenReturn(Mono.just(expectedResponse));

        webClient.patch()
            .uri("/emd/tpp/{tppId}", "tppId")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(patch)
            .exchange()
            .expectStatus().isOk()
            .expectBody(TppDTOWithoutTokenSection.class)
            .consumeWith(response -> {
                TppDTOWithoutTokenSection resultResponse = response.getResponseBody();
                Assertions.assertNotNull(resultResponse);
                Assertions.assertEquals(expectedResponse, resultResponse);
            });
    }

    @Test
    void patchTppDetails_PartialFields_Ok() {
        TppDTOPatch partialPatch = getMockTppDtoPatchPartial();
        TppDTOWithoutTokenSection expectedResponse = getMockTppDtoWithoutTokenSection();

        Mockito.when(tppService.patchTppDetails("tppId", partialPatch))
            .thenReturn(Mono.just(expectedResponse));

        webClient.patch()
            .uri("/emd/tpp/{tppId}", "tppId")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(partialPatch)
            .exchange()
            .expectStatus().isOk()
            .expectBody(TppDTOWithoutTokenSection.class)
            .consumeWith(response -> {
                TppDTOWithoutTokenSection resultResponse = response.getResponseBody();
                Assertions.assertNotNull(resultResponse);
                Assertions.assertEquals(expectedResponse, resultResponse);
            });
    }

    @Test
    void deleteTpp_ok() {
        TppDTO serviceResponse = getMockTppDto();
        TppDTOWithoutTokenSection expectedResponse = getMockTppDtoWithoutTokenSection();

        Mockito.when(tppService.deleteTpp("tppId")).thenReturn(Mono.just(serviceResponse));

        webClient.delete()
            .uri("/emd/tpp/{tppId}", "tppId" )
            .exchange()
            .expectStatus().isOk()
            .expectBody(TppDTOWithoutTokenSection.class)
            .consumeWith(response -> {
                TppDTOWithoutTokenSection resultResponse = response.getResponseBody();
                Assertions.assertNotNull(resultResponse);
                Assertions.assertEquals(expectedResponse, resultResponse);
            });
    }

    @Test
    void updateTokenSection_Ok() {
        TokenSectionDTO tokenSectionDTO = getMockTokenSectionDto();

        Mockito.when(tppService.updateTokenSection("tppId", tokenSectionDTO))
            .thenReturn(Mono.just(tokenSectionDTO));

        webClient.put()
            .uri("/emd/tpp/update/{tppId}/token", "tppId" )
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(tokenSectionDTO)
            .exchange()
            .expectStatus().isOk()
            .expectBody(TokenSectionDTO.class)
            .consumeWith(response -> {
                TokenSectionDTO resultResponse = response.getResponseBody();
                Assertions.assertNotNull(resultResponse);
                Assertions.assertEquals(tokenSectionDTO, resultResponse);
            });
    }

    @Test
    void save_Ok() {
        TppDTO tppDto = getMockTppDto();

        Mockito.when(tppService.createNewTpp(eq(tppDto), anyString()))
            .thenReturn(Mono.just(tppDto));

        webClient.post()
            .uri("/emd/tpp/save")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(tppDto)
            .exchange()
            .expectStatus().isOk()
            .expectBody(TppDTO.class)
            .consumeWith(response -> {
                TppDTO resultResponse = response.getResponseBody();
                Assertions.assertNotNull(resultResponse);
                Assertions.assertEquals(tppDto, resultResponse);
            });
    }

    @Test
    void stateUpdate_Ok()  {
        TppDTO tppDto = getMockTppDto();

        Mockito.when(tppService.updateState(tppDto.getTppId(), tppDto.getState()))
            .thenReturn(Mono.just(tppDto));

        webClient.put()
            .uri("/emd/tpp")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(tppDto)
            .exchange()
            .expectStatus().isOk()
            .expectBody(TppDTO.class)
            .consumeWith(response -> {
                TppDTO resultResponse = response.getResponseBody();
                Assertions.assertNotNull(resultResponse);
                Assertions.assertEquals(tppDto, resultResponse);
            });
    }

    @Test
    void isPaymentEnabled_NoContent()  {
        TppDTO tppDto = getMockTppDto();
        TppUpdateIsPaymentEnabled isPaymentEnabled = getMockIsPaymentEnabled();

        Mockito.when(tppService.updateIsPaymentEnabled(tppDto.getTppId(), isPaymentEnabled.getIsPaymentEnabled()))
            .thenReturn(Mono.just(tppDto));

        webClient.put()
            .uri("/emd/tpp/{tppId}/payment-enabled", tppDto.getTppId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(isPaymentEnabled)
            .exchange()
            .expectStatus().isNoContent()
            .expectBody().isEmpty();
    }

    @Test
    void getTppDetails_Ok()  {
        TppDTOWithoutTokenSection tppDtoNoToken = getMockTppDtoWithoutTokenSection();

        Mockito.when(tppService.getTppDetails(tppDtoNoToken.getTppId()))
            .thenReturn(Mono.just(tppDtoNoToken));

        webClient.get()
            .uri("/emd/tpp/{tppId}", tppDtoNoToken.getTppId())
            .exchange()
            .expectStatus().isOk()
            .expectBody(TppDTOWithoutTokenSection.class)
            .consumeWith(response -> {
                TppDTOWithoutTokenSection resultResponse = response.getResponseBody();
                Assertions.assertNotNull(resultResponse);
                Assertions.assertEquals(tppDtoNoToken, resultResponse);
            });
    }

    @Test
    void getTppByEntityId_Ok()  {
        TppDTOWithoutTokenSection tppDtoNoToken = getMockTppDtoWithoutTokenSection();

        Mockito.when(tppService.getTppByEntityId(tppDtoNoToken.getEntityId()))
            .thenReturn(Mono.just(tppDtoNoToken));

        webClient.get()
            .uri("/emd/tpp/entityId/{entityId}", tppDtoNoToken.getEntityId())
            .exchange()
            .expectStatus().isOk()
            .expectBody(TppDTOWithoutTokenSection.class)
            .consumeWith(response -> {
                TppDTOWithoutTokenSection resultResponse = response.getResponseBody();
                Assertions.assertNotNull(resultResponse);
                Assertions.assertEquals(tppDtoNoToken, resultResponse);
            });
    }

    @Test
    void getFullTppByEntityId_Ok() {
        TppDTO tppDto = getMockTppDto();
        Mockito.when(tppService.getFullTppByEntityId(tppDto.getEntityId()))
                .thenReturn(Mono.just(tppDto));

        webClient.get()
                .uri("/emd/tpp/entityId/{entityId}/full", tppDto.getEntityId())
                .header("X-API-Version", "1")
                .exchange()
                .expectStatus().isOk()
                .expectBody(TppDTO.class)
                .consumeWith(response -> Assertions.assertEquals(tppDto, response.getResponseBody()));
    }

    @Test
    void getFullTppByEntityId_RequiresSupportedApiVersion() {
        String entityId = getMockTppDto().getEntityId();

        webClient.get()
                .uri("/emd/tpp/entityId/{entityId}/full", entityId)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("INVALID_API_VERSION");

        webClient.get()
                .uri("/emd/tpp/entityId/{entityId}/full", entityId)
                .header("X-API-Version", "2")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("INVALID_API_VERSION");

        Mockito.verifyNoInteractions(tppService);
    }

    @Test
    void getTokenSection_Ok()  {
        TokenSectionDTO tokenSectionDTO = getMockTokenSectionDto();

        Mockito.when(tppService.getTokenSection("tppId"))
            .thenReturn(Mono.just(tokenSectionDTO));

        webClient.get()
            .uri("/emd/tpp/{tppId}/token", "tppId")
            .exchange()
            .expectStatus().isOk()
            .expectBody(TokenSectionDTO.class)
            .consumeWith(response -> {
                TokenSectionDTO resultResponse = response.getResponseBody();
                Assertions.assertNotNull(resultResponse);
                Assertions.assertEquals(tokenSectionDTO, resultResponse);
            });
    }

    @Test
    void filterEnabled_Ok() {
        TppIdList idList = getMockTppIdList();
        List<TppDTO> dtoList = getMockTppDtoList();

        Mockito.when(tppService.filterEnabledList(idList.getIds(), idList.getRecipientId())).thenReturn(Mono.just(dtoList));

        webClient.post()
            .uri("/emd/tpp/list")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(idList)
            .exchange()
            .expectStatus().isOk()
            .expectBodyList(TppDTO.class)
            .consumeWith(response -> {
                List<TppDTO> resultResponse = response.getResponseBody();
                Assertions.assertNotNull(resultResponse);
                Assertions.assertEquals(dtoList.size(), resultResponse.size());
                Assertions.assertTrue(resultResponse.containsAll(dtoList));
            });
    }

    @Test
    void getTppsBatch_Ok_ReturnsOnlyRequiredFieldsAndMissingIds() {
        TppBatchRequestDTO request = new TppBatchRequestDTO(List.of("tpp-1", "tpp-missing"));
        TppBatchResponseDTO response = TppBatchResponseDTO.builder()
                .results(List.of(new TppBatchItemDTO("tpp-1", "Business", "entity-1")))
                .missingTppIds(List.of("tpp-missing"))
                .build();
        Mockito.when(tppService.getTppsBatch(request.getIds())).thenReturn(Mono.just(response));

        webClient.post()
                .uri("/emd/tpp/batch")
                .header("X-API-Version", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.results[0].tppId").isEqualTo("tpp-1")
                .jsonPath("$.results[0].businessName").isEqualTo("Business")
                .jsonPath("$.results[0].entityId").isEqualTo("entity-1")
                .jsonPath("$.missingTppIds[0]").isEqualTo("tpp-missing")
                .jsonPath("$.results[0].clientId").doesNotExist()
                .jsonPath("$.results[0].tokenSection").doesNotExist()
                .jsonPath("$.results[0].authenticationUrl").doesNotExist();
    }

    @Test
    void getTppsBatch_RejectsMissingOrUnknownApiVersion() {
        TppBatchRequestDTO request = new TppBatchRequestDTO(List.of("tpp-1"));

        webClient.post()
                .uri("/emd/tpp/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("INVALID_API_VERSION");

        webClient.post()
                .uri("/emd/tpp/batch")
                .header("X-API-Version", "2")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("INVALID_API_VERSION");

        Mockito.verifyNoInteractions(tppService);
    }

    @Test
    void getTppsBatch_ValidatesEmptyBlankAndOversizedIds() {
        assertBatchValidationFailure(new TppBatchRequestDTO(List.of()));
        assertBatchValidationFailure(new TppBatchRequestDTO(null));
        assertBatchValidationFailure(new TppBatchRequestDTO(java.util.Arrays.asList((String) null)));
        assertBatchValidationFailure(new TppBatchRequestDTO(List.of(" ", "tpp-1")));
        assertBatchValidationFailure(new TppBatchRequestDTO(java.util.Collections.nCopies(101, "tpp-1")));

        Mockito.verifyNoInteractions(tppService);
    }

    private void assertBatchValidationFailure(TppBatchRequestDTO request) {
        webClient.post()
                .uri("/emd/tpp/batch")
                .header("X-API-Version", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void testConnection() {
        NetworkResponseDTO networkResponseDTO = new NetworkResponseDTO();
        networkResponseDTO.setMessage("tppName ha raggiunto i nostri sistemi");
        networkResponseDTO.setCode("PAGOPA_NETWORK_TEST");

        Mockito.when(tppService.testConnection("tppName")).thenReturn(Mono.just(networkResponseDTO));

        webClient.get()
            .uri("/emd/tpp/network/connection/{tppName}","tppName")
            .exchange()
            .expectStatus().isOk()
            .expectBody(NetworkResponseDTO.class)
            .consumeWith(response -> {
                NetworkResponseDTO resultResponse = response.getResponseBody();
                Assertions.assertNotNull(resultResponse);
                // Aggiunto controllo sul contenuto per completezza
                Assertions.assertEquals(networkResponseDTO.getCode(), resultResponse.getCode());
            });
    }

  @Test
  void getAllWhitelistRecipientId_Ok() {
    Map<String, List<String>> whitelistMap = Map.of(
        "TPP001", List.of("REC001", "REC002"),
        "TPP002", List.of("REC003")
    );

    Mockito.when(tppService.getAllWhitelistRecipientId())
        .thenReturn(Mono.just(whitelistMap));

    webClient.get()
        .uri("/emd/tpp/whitelist")
        .exchange()
        .expectStatus().isOk()
        .expectBody(new ParameterizedTypeReference<Map<String, List<String>>>() {})
        .consumeWith(response -> {
          Map<String, List<String>> resultResponse = response.getResponseBody();
          Assertions.assertNotNull(resultResponse);
          Assertions.assertEquals(whitelistMap.size(), resultResponse.size());
          Assertions.assertEquals(whitelistMap, resultResponse);
        });
  }

  @Test
  void getTppWhitelistRecipientId_Ok() {
    List<String> recipientIds = List.of("REC001", "REC002", "REC003");

    Mockito.when(tppService.getTppWhitelistRecipientId("tppId"))
        .thenReturn(Mono.just(recipientIds));

    webClient.get()
        .uri("/emd/tpp/{tppId}/whitelist", "tppId")
        .exchange()
        .expectStatus().isOk()
        .expectBody(new ParameterizedTypeReference<List<String>>() {})
        .consumeWith(response -> {
          List<String> resultResponse = response.getResponseBody();
          Assertions.assertNotNull(resultResponse);
          Assertions.assertEquals(recipientIds.size(), resultResponse.size());
          Assertions.assertTrue(resultResponse.containsAll(recipientIds));
        });
  }

  @Test
  void insertRecipientIdOnWhitelist_Created() {
    RecipientIdOnWhitelistDTO recipientDto = new RecipientIdOnWhitelistDTO();
    recipientDto.setRecipientId("REC001");

    Mockito.when(tppService.insertRecipientIdOnWhitelist("tppId", "REC001"))
        .thenReturn(Mono.empty());

    webClient.post()
        .uri("/emd/tpp/{tppId}/whitelist", "tppId")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(recipientDto)
        .exchange()
        .expectStatus().isCreated()
        .expectBody().isEmpty();
  }

  @Test
  void insertRecipientIdOnWhitelist_Created_Removing_Spaces() {
    RecipientIdOnWhitelistDTO recipientDto = new RecipientIdOnWhitelistDTO();
    recipientDto.setRecipientId("  REC001  ");

    Mockito.when(tppService.insertRecipientIdOnWhitelist("tppId", "REC001"))
        .thenReturn(Mono.empty());

    webClient.post()
        .uri("/emd/tpp/{tppId}/whitelist", "tppId")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(recipientDto)
        .exchange()
        .expectStatus().isCreated()
        .expectBody().isEmpty();
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 100})
  void insertRecipientIdOnWhitelist_ValidSize_Ok(int length) {
    String recipientId = "a".repeat(length);
    RecipientIdOnWhitelistDTO recipientDto = new RecipientIdOnWhitelistDTO();
    recipientDto.setRecipientId(recipientId);

    Mockito.when(tppService.insertRecipientIdOnWhitelist(eq("tppId"), anyString()))
        .thenReturn(Mono.empty());

    webClient.post()
        .uri("/emd/tpp/{tppId}/whitelist", "tppId")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(recipientDto)
        .exchange()
        .expectStatus().is2xxSuccessful();

    Mockito.verify(tppService).insertRecipientIdOnWhitelist("tppId", recipientId);
  }


  @Test
  void insertRecipientIdOnWhitelist_Empty_BadRequest() {
    RecipientIdOnWhitelistDTO recipientDto = new RecipientIdOnWhitelistDTO();
    recipientDto.setRecipientId("");

    webClient.post()
        .uri("/emd/tpp/{tppId}/whitelist", "tppId")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(recipientDto)
        .exchange()
        .expectStatus().isBadRequest()
        .expectBody()
        .jsonPath("$.code").isEqualTo("TPP_BAD_REQUEST")
        .jsonPath("$.message").value(String.class, message ->
            assertThat(message).contains(
                "[recipientId]: recipientId must not be blank",
                "[recipientId]: The recipientId field must be between 1 and 100"));

    Mockito.verifyNoInteractions(tppService);
  }

  @Test
  void insertRecipientIdOnWhitelist_Null_BadRequest() {
    RecipientIdOnWhitelistDTO recipientDto = new RecipientIdOnWhitelistDTO();
    recipientDto.setRecipientId(null);

    webClient.post()
        .uri("/emd/tpp/{tppId}/whitelist", "tppId")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(recipientDto)
        .exchange()
        .expectStatus().isBadRequest()
        .expectBody()
        .jsonPath("$.code").isEqualTo("TPP_BAD_REQUEST")
        .jsonPath("$.message").isEqualTo("[recipientId]: recipientId must not be blank");

  }

  @Test
  void insertRecipientIdOnWhitelist_TooLong_BadRequest() {
    RecipientIdOnWhitelistDTO recipientDto = new RecipientIdOnWhitelistDTO();
    recipientDto.setRecipientId("a".repeat(101));

    webClient.post()
        .uri("/emd/tpp/{tppId}/whitelist", "tppId")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(recipientDto)
        .exchange()
        .expectStatus().isBadRequest()
        .expectBody()
        .jsonPath("$.code").isEqualTo("TPP_BAD_REQUEST")
        .jsonPath("$.message")
        .isEqualTo("[recipientId]: The recipientId field must be between 1 and 100");

    Mockito.verifyNoInteractions(tppService);
  }

  @Test
  void removeRecipientIdOnWhitelist_NoContent() {
    Mockito.when(tppService.removeRecipientIdOnWhitelist("tppId", "recipientId"))
        .thenReturn(Mono.empty());

    webClient.delete()
        .uri("/emd/tpp/{tppId}/whitelist/{recipientId}", "tppId", "recipientId")
        .exchange()
        .expectStatus().isNoContent()
        .expectBody().isEmpty();
  }

  @Test
  void updateRecipientIdOnWhitelist_NoContent() {
    List<String> recipientIds = List.of("REC001", "REC002", "REC003");

    Mockito.when(tppService.updateRecipientIdOnWhitelist("tppId", recipientIds))
        .thenReturn(Mono.empty());

    webClient.put()
        .uri("/emd/tpp/{tppId}/whitelist", "tppId")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(recipientIds)
        .exchange()
        .expectStatus().isNoContent()
        .expectBody().isEmpty();
  }

  @Test
  void searchTpps_byEntityId_Ok() {
    TppDTOWithoutTokenSection tppDtoNoToken = getMockTppDtoWithoutTokenSection();
    TppSearchResponseDTO serviceResponse = TppSearchResponseDTO.builder()
        .content(List.of(tppDtoNoToken))
        .page(0)
        .size(10)
        .totalElements(1L)
        .totalPages(1)
        .build();

    Mockito.when(tppService.searchTpps("entityId01234567", null, 0, 10, null))
        .thenReturn(Mono.just(serviceResponse));

    webClient.get()
        .uri(uriBuilder -> uriBuilder.path("/emd/tpp/search")
            .queryParam("entityId", "entityId01234567")
            .queryParam("page", 0)
            .queryParam("size", 10)
            .build())
        .exchange()
        .expectStatus().isOk()
        .expectBody(TppSearchResponseDTO.class)
        .consumeWith(response -> {
          TppSearchResponseDTO resultResponse = response.getResponseBody();
          Assertions.assertNotNull(resultResponse);
          Assertions.assertEquals(1, resultResponse.getContent().size());
          Assertions.assertEquals(1L, resultResponse.getTotalElements());
          Assertions.assertEquals(1, resultResponse.getTotalPages());
        });
  }

  @Test
  void searchTpps_byBusinessName_Ok() {
    TppDTOWithoutTokenSection tppDtoNoToken = getMockTppDtoWithoutTokenSection();
    TppSearchResponseDTO serviceResponse = TppSearchResponseDTO.builder()
        .content(List.of(tppDtoNoToken))
        .page(0)
        .size(10)
        .totalElements(1L)
        .totalPages(1)
        .build();

    Mockito.when(tppService.searchTpps(null, "business", 0, 10, null))
        .thenReturn(Mono.just(serviceResponse));

    webClient.get()
        .uri(uriBuilder -> uriBuilder.path("/emd/tpp/search")
            .queryParam("businessName", "business")
            .build())
        .exchange()
        .expectStatus().isOk()
        .expectBody(TppSearchResponseDTO.class)
        .consumeWith(response -> {
          TppSearchResponseDTO resultResponse = response.getResponseBody();
          Assertions.assertNotNull(resultResponse);
          Assertions.assertEquals(1, resultResponse.getContent().size());
        });
  }

  @Test
  void searchTpps_defaultPagination_Ok() {
    TppSearchResponseDTO serviceResponse = TppSearchResponseDTO.builder()
        .content(List.of())
        .page(0)
        .size(10)
        .totalElements(0L)
        .totalPages(0)
        .build();

    Mockito.when(tppService.searchTpps(null, "business", 0, 10, null))
        .thenReturn(Mono.just(serviceResponse));

    webClient.get()
        .uri(uriBuilder -> uriBuilder.path("/emd/tpp/search")
            .queryParam("businessName", "business")
            .build())
        .exchange()
        .expectStatus().isOk()
        .expectBody(TppSearchResponseDTO.class)
        .consumeWith(response -> {
          TppSearchResponseDTO resultResponse = response.getResponseBody();
          Assertions.assertNotNull(resultResponse);
          Assertions.assertTrue(resultResponse.getContent().isEmpty());
        });
  }

  @Test
  void searchTpps_negativePage_delegatesToServiceAndNormalizes() {
    // negative page is passed through to the service, which normalizes it gracefully
    TppSearchResponseDTO serviceResponse = TppSearchResponseDTO.builder()
        .content(List.of())
        .page(0)
        .size(10)
        .totalElements(0L)
        .totalPages(0)
        .build();

    Mockito.when(tppService.searchTpps(null, "business", -1, 10, null))
        .thenReturn(Mono.just(serviceResponse));

    webClient.get()
        .uri(uriBuilder -> uriBuilder.path("/emd/tpp/search")
            .queryParam("businessName", "business")
            .queryParam("page", -1)
            .build())
        .exchange()
        .expectStatus().isOk()
        .expectBody(TppSearchResponseDTO.class)
        .consumeWith(response -> {
          TppSearchResponseDTO resultResponse = response.getResponseBody();
          Assertions.assertNotNull(resultResponse);
          Assertions.assertEquals(0, resultResponse.getPage());
        });
  }

  @Test
  void searchTpps_zeroSize_delegatesToServiceAndNormalizes() {
    // size 0 is passed through to the service, which falls back to the default page size
    TppSearchResponseDTO serviceResponse = TppSearchResponseDTO.builder()
        .content(List.of())
        .page(0)
        .size(10)
        .totalElements(0L)
        .totalPages(0)
        .build();

    Mockito.when(tppService.searchTpps(null, "business", 0, 0, null))
        .thenReturn(Mono.just(serviceResponse));

    webClient.get()
        .uri(uriBuilder -> uriBuilder.path("/emd/tpp/search")
            .queryParam("businessName", "business")
            .queryParam("size", 0)
            .build())
        .exchange()
        .expectStatus().isOk()
        .expectBody(TppSearchResponseDTO.class)
        .consumeWith(response -> {
          TppSearchResponseDTO resultResponse = response.getResponseBody();
          Assertions.assertNotNull(resultResponse);
          Assertions.assertEquals(10, resultResponse.getSize());
        });
  }

    @Test
    void testAuthConnection_Ok() {
        String tppId = "tppId";
        TppConnectionResponseDTO expectedResponse = TppConnectionResponseDTO.builder()
                .status("SUCCESS")
                .httpStatus(200)
                .responseTime(150L)
                .description("Connection established successfully")
                .build();

        Mockito.when(tppService.testAuthConnection(tppId))
            .thenReturn(Mono.just(expectedResponse));

        webClient.get()
            .uri(uriBuilder -> uriBuilder.path("/emd/tpp/" + tppId + "/network/connection/test").build())
            .exchange()
            .expectStatus().isOk()
            .expectBody(TppConnectionResponseDTO.class)
            .consumeWith(response -> {
                TppConnectionResponseDTO result = response.getResponseBody();
                Assertions.assertNotNull(result);
                Assertions.assertEquals("SUCCESS", result.getStatus());
                Assertions.assertEquals(200, result.getHttpStatus());
                Assertions.assertEquals(150L, result.getResponseTime());
            });
    }

    @Test
    void testAuthConnection_NotFound() {
        String tppId = "unknownTpp";
        var expectedException = new ClientExceptionWithBody(
                HttpStatus.NOT_FOUND, "TPP_NOT_FOUND", "Tpp not found");
        
        Mockito.when(tppService.testAuthConnection(tppId))
                .thenReturn(Mono.error(expectedException));

        webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/emd/tpp/" + tppId + "/network/connection/test").build())
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.code").isEqualTo("TPP_NOT_FOUND");
    }

    // ---------------------------------------------------------------------------------------------
    // Agent link version key validation (keys persisted as Cosmos/Mongo field names cannot contain
    // a dot). A valid VersionDetails nested under a dotted key must still be rejected at request
    // binding time, before any service invocation. Keys without a dot must be accepted.
    // ---------------------------------------------------------------------------------------------

    /** Body JSON with an agentLinks version key, letting us control the exact key under test. */
    private static String tppDtoJsonWithVersionKey(String versionKey) {
        return String.format("""
                {
                  "tppId": "tppId",
                  "entityId": "entityId01234567",
                  "businessName": "businessName",
                  "messageUrl": "https://www.messageUrl.it",
                  "authenticationUrl": "https://www.authUrl.it",
                  "authenticationType": "OAUTH2",
                  "pspDenomination": "psp",
                  "isPaymentEnabled": true,
                  "agentLinks": {
                    "ios": {
                      "fallBackLink": "https://www.fallback.it",
                      "versions": {
                        "%s": { "link": "https://www.versionlink.it" }
                      }
                    }
                  }
                }
                """, versionKey);
    }

    private static String patchJsonWithVersionKey(String versionKey) {
        return String.format("""
                {
                  "agentLinks": {
                    "ios": {
                      "fallBackLink": "https://www.fallback.it",
                      "versions": {
                        "%s": { "link": "https://www.versionlink.it" }
                      }
                    }
                  }
                }
                """, versionKey);
    }

    @Test
    void save_RejectsDottedAgentLinkVersionKey_WithoutInvokingService() {
        webClient.post()
                .uri("/emd/tpp/save")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(tppDtoJsonWithVersionKey("v1.0.0"))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("TPP_BAD_REQUEST");

        Mockito.verifyNoInteractions(tppService);
    }

    @Test
    void updateTppDetails_RejectsDottedAgentLinkVersionKey_WithoutInvokingService() {
        webClient.put()
                .uri("/emd/tpp/update")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(tppDtoJsonWithVersionKey("v1.0.0"))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("TPP_BAD_REQUEST");

        Mockito.verifyNoInteractions(tppService);
    }

    @Test
    void patchTppDetails_RejectsDottedAgentLinkVersionKey_WithoutInvokingService() {
        webClient.patch()
                .uri("/emd/tpp/{tppId}", "tppId")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(patchJsonWithVersionKey("v1.0.0"))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("TPP_BAD_REQUEST");

        Mockito.verifyNoInteractions(tppService);
    }

    @Test
    void save_AcceptsAgentLinkVersionKeyWithoutDot() {
        Mockito.when(tppService.createNewTpp(any(TppDTO.class), anyString()))
                .thenReturn(Mono.just(getMockTppDto()));

        webClient.post()
                .uri("/emd/tpp/save")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(tppDtoJsonWithVersionKey("v1"))
                .exchange()
                .expectStatus().isOk();

        Mockito.verify(tppService).createNewTpp(any(TppDTO.class), anyString());
    }

    @Test
    void updateTppDetails_AcceptsAgentLinkVersionKeyWithoutDot() {
        Mockito.when(tppService.updateTppDetails(any(TppDTOWithoutTokenSection.class)))
                .thenReturn(Mono.just(getMockTppDtoWithoutTokenSection()));

        webClient.put()
                .uri("/emd/tpp/update")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(tppDtoJsonWithVersionKey("v1"))
                .exchange()
                .expectStatus().isOk();

        Mockito.verify(tppService).updateTppDetails(any(TppDTOWithoutTokenSection.class));
    }

    @Test
    void patchTppDetails_AcceptsAgentLinkVersionKeyWithoutDot() {
        Mockito.when(tppService.patchTppDetails(eq("tppId"), any(TppDTOPatch.class)))
                .thenReturn(Mono.just(getMockTppDtoWithoutTokenSection()));

        webClient.patch()
                .uri("/emd/tpp/{tppId}", "tppId")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(patchJsonWithVersionKey("v1"))
                .exchange()
                .expectStatus().isOk();

        Mockito.verify(tppService).patchTppDetails(eq("tppId"), any(TppDTOPatch.class));
    }

    @Test
    void patchTppDetails_WithoutAgentLinks_StillInvokesService() {
        Mockito.when(tppService.patchTppDetails(eq("tppId"), any(TppDTOPatch.class)))
                .thenReturn(Mono.just(getMockTppDtoWithoutTokenSection()));

        webClient.patch()
                .uri("/emd/tpp/{tppId}", "tppId")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"businessName\": \"onlyBusinessName\"}")
                .exchange()
                .expectStatus().isOk();

        Mockito.verify(tppService).patchTppDetails(eq("tppId"), any(TppDTOPatch.class));
    }

}