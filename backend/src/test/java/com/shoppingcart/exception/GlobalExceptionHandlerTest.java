package com.shoppingcart.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleNotFound_returns404WithMessage() {
        ProblemDetail pd = handler.handleNotFound(new ResourceNotFoundException("Widget not found"));
        assertThat(pd.getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
        assertThat(pd.getDetail()).contains("Widget not found");
    }

    @Test
    void handleBadRequest_returns400WithMessage() {
        ProblemDetail pd = handler.handleBadRequest(new BadRequestException("Invalid quantity"));
        assertThat(pd.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(pd.getDetail()).contains("Invalid quantity");
    }

    @Test
    void handleValidation_returns400WithFieldErrors() throws Exception {
        var target       = new Object();
        var bindingResult = new BeanPropertyBindingResult(target, "reviewRequest");
        bindingResult.addError(new FieldError("reviewRequest", "rating", "must be between 1 and 5"));

        var ex = new MethodArgumentNotValidException(
                new org.springframework.core.MethodParameter(
                        Object.class.getMethod("toString"), -1),
                bindingResult);

        ProblemDetail pd = handler.handleValidation(ex);
        assertThat(pd.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(pd.getDetail()).contains("rating").contains("must be between 1 and 5");
    }

    @Test
    void handleGeneric_returns500() {
        ProblemDetail pd = handler.handleGeneric(new RuntimeException("unexpected"));
        assertThat(pd.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value());
        assertThat(pd.getDetail()).contains("unexpected error");
    }
}
