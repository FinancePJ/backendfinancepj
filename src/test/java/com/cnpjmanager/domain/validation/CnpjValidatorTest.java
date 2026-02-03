package com.cnpjmanager.domain.validation;

import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;

class CnpjValidatorTest {

    private CnpjValidator.CnpjConstraintValidator validator;

    @Mock
    private ConstraintValidatorContext context;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        validator = new CnpjValidator.CnpjConstraintValidator();
    }

    @Test
    @DisplayName("Deve aceitar CNPJ válido com formatação")
    void deveAceitarCnpjValidoComFormatacao() {
        // CNPJs válidos de teste
        assertTrue(validator.isValid("11.222.333/0001-81", context));
    }

    @Test
    @DisplayName("Deve aceitar CNPJ válido sem formatação")
    void deveAceitarCnpjValidoSemFormatacao() {
        assertTrue(validator.isValid("11222333000181", context));
    }

    @Test
    @DisplayName("Deve aceitar valor nulo")
    void deveAceitarValorNulo() {
        assertTrue(validator.isValid(null, context));
    }

    @Test
    @DisplayName("Deve aceitar valor vazio")
    void deveAceitarValorVazio() {
        assertTrue(validator.isValid("", context));
    }

    @ParameterizedTest
    @DisplayName("Deve rejeitar CNPJs com todos dígitos iguais")
    @ValueSource(strings = {
            "00.000.000/0000-00",
            "11111111111111",
            "22222222222222",
            "99999999999999"
    })
    void deveRejeitarCnpjsComTodosDigitosIguais(String cnpj) {
        assertFalse(validator.isValid(cnpj, context));
    }

    @ParameterizedTest
    @DisplayName("Deve rejeitar CNPJs inválidos")
    @ValueSource(strings = {
            "11.222.333/0001-00",  // Dígitos verificadores inválidos
            "12345678901234",       // Dígitos inválidos
            "123456789012",         // Menos de 14 dígitos
            "123456789012345"       // Mais de 14 dígitos
    })
    void deveRejeitarCnpjsInvalidos(String cnpj) {
        assertFalse(validator.isValid(cnpj, context));
    }
}
