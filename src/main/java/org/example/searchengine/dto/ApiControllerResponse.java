package org.example.searchengine.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class ApiControllerResponse {
    private final Boolean result;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private final String error;

    public static ApiControllerResponse success() {
        return new ApiControllerResponse(true, null);
    }

    public static ApiControllerResponse failure(String errorMessage) {
        return new ApiControllerResponse(false, errorMessage);
    }
}
