package com.banking.beneficiary_service.exception;

import com.banking.beneficiary_service.dto.BeneficiaryRequestDto;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BeneficiaryExceptionHandlerTest {

    @Test
    void validationErrorsReturnFieldMessagesWithoutRejectedValues() throws Exception {
        BeneficiaryRequestDto request = new BeneficiaryRequestDto(
                1L, "Test", "123", "Test Bank", "ICICI001920",
                null, null, null
        );
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(request, "beneficiaryRequestDto");
        bindingResult.addError(new FieldError(
                "beneficiaryRequestDto",
                "ifscCode",
                "ICICI001920",
                false,
                new String[]{"Pattern.beneficiaryRequestDto.ifscCode"},
                null,
                "IFSC code must be 11 characters in the format ABCD0XXXXXX"
        ));

        Method method = getClass().getDeclaredMethod(
                "beneficiaryEndpoint",
                Long.class,
                BeneficiaryRequestDto.class
        );
        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(
                new MethodParameter(method, 1),
                bindingResult
        );

        var response = new BeneficiaryExceptionHandler().handleBeanValidation(exception);

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
        assertEquals("Request validation failed.", response.getDetail());
        assertEquals(
                Map.of(
                        "ifscCode",
                        List.of("IFSC code must be 11 characters in the format ABCD0XXXXXX")
                ),
                response.getProperties().get("errors")
        );
    }

    private void beneficiaryEndpoint(Long customerId, BeneficiaryRequestDto request) {
    }
}
