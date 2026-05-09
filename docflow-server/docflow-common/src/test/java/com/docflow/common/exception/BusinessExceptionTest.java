package com.docflow.common.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

class BusinessExceptionTest {

    @Test
    void notFoundShouldReturn404() {
        var ex = BusinessException.notFound("Document not found");
        assertThat(ex.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(ex.getCode()).isEqualTo("NOT_FOUND");
        assertThat(ex.getMessage()).isEqualTo("Document not found");
    }

    @Test
    void badRequestShouldReturn400() {
        var ex = BusinessException.badRequest("Invalid input");
        assertThat(ex.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void unauthorizedShouldReturn401() {
        var ex = BusinessException.unauthorized("Token expired");
        assertThat(ex.getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void forbiddenShouldReturn403() {
        var ex = BusinessException.forbidden("Access denied");
        assertThat(ex.getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void conflictShouldReturn409() {
        var ex = BusinessException.conflict("Already exists");
        assertThat(ex.getStatus()).isEqualTo(HttpStatus.CONFLICT);
    }
}
