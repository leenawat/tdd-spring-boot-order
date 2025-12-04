package io.jay.tddspringbootorderinsideout.authentication.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jay.tddspringbootorderinsideout.authentication.rest.dto.SignupRequestDto;
import io.jay.tddspringbootorderinsideout.authentication.rest.dto.TokenResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext
public class ApiSignupControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void test_apiSignup_returnsTokenResponse() throws Exception {
        mockMvc.perform(post("/api/signup")
                .content("{\"email\":\"test@example.com\",\"password\":\"password\"}")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists())
                .andExpect(jsonPath("$.accessToken").isString())
                .andExpect(jsonPath("$.refreshToken").isString());
    }

    @Test
    void test_apiSignup_returnsValidTokenResponse() throws Exception {
        String response = mockMvc.perform(post("/api/signup")
                .content("{\"email\":\"test2@example.com\",\"password\":\"password\"}")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        TokenResponse tokenResponse = objectMapper.readValue(response, TokenResponse.class);
        org.junit.jupiter.api.Assertions.assertNotNull(tokenResponse.getAccessToken());
        org.junit.jupiter.api.Assertions.assertNotNull(tokenResponse.getRefreshToken());
        org.junit.jupiter.api.Assertions.assertFalse(tokenResponse.getAccessToken().isEmpty());
        org.junit.jupiter.api.Assertions.assertFalse(tokenResponse.getRefreshToken().isEmpty());
    }
}