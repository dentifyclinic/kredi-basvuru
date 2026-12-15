package com.murat.kredibasvuru.application.api;

import com.murat.kredibasvuru.application.CreditApplicationService;
import com.murat.kredibasvuru.common.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CreditApplicationController.class)
public class CreditApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CreditApplicationService creditApplicationService;

    @Test
    void shouldReturn201_whenRequestIsValid() throws Exception {
        UUID applicationId = UUID.randomUUID();
        when(creditApplicationService.submit("Ahmet", BigDecimal.valueOf(50000))).thenReturn(applicationId);

        mockMvc.perform(post("/api/credit-applications")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"customerName":"Ahmet","amount":50000}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.applicationId").value(applicationId.toString()));
    }

    @Test
    void shouldReturn400_whenAmountIsNegative() throws Exception {

        mockMvc.perform(post("/api/credit-applications")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"customerName":"Ahmet","amount":-5}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount").exists());
        verifyNoInteractions(creditApplicationService);
    }

    @Test
    void shouldReturn400_whenServiceThrowsBusinessException() throws Exception {

        when(creditApplicationService.submit(any(), any())).thenThrow(new BusinessException("Business exception"));

        mockMvc.perform(post("/api/credit-applications")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                         {"customerName":"Ahmet","amount":5}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Business exception"));
    }
}
