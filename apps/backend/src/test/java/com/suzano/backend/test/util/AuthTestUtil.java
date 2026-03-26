package com.suzano.backend.test.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.suzano.backend.auth.dto.AuthResponseDTO;
import com.suzano.backend.auth.dto.LoginRequestDTO;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

public class AuthTestUtil {
    public static String obtainAccessToken(MockMvc mockMvc, ObjectMapper objectMapper, String email, String password) throws Exception {
        LoginRequestDTO loginRequest = new LoginRequestDTO(email, password);
        MvcResult result = mockMvc.perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest))
        ).andReturn();
        String response = result.getResponse().getContentAsString();
        AuthResponseDTO auth = objectMapper.readValue(response, AuthResponseDTO.class);
        return auth.accessToken();
    }
}
