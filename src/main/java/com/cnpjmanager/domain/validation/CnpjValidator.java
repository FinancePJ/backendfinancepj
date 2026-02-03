package com.cnpjmanager.domain.validation;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Validador customizado para CNPJ.
 * Valida o formato e os dígitos verificadores.
 */
@Documented
@Constraint(validatedBy = CnpjValidator.CnpjConstraintValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface CnpjValidator {
    
    String message() default "CNPJ inválido";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    class CnpjConstraintValidator implements ConstraintValidator<CnpjValidator, String> {

        @Override
        public boolean isValid(String cnpj, ConstraintValidatorContext context) {
            if (cnpj == null || cnpj.isEmpty()) {
                return true; // Deixa @NotBlank tratar
            }

            // Remove caracteres não numéricos
            String cnpjNumerico = cnpj.replaceAll("[^0-9]", "");

            // Verifica se tem 14 dígitos
            if (cnpjNumerico.length() != 14) {
                return false;
            }

            // Verifica se não são todos iguais
            if (cnpjNumerico.matches("(\\d)\\1{13}")) {
                return false;
            }

            // Calcula primeiro dígito verificador
            int[] pesos1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
            int soma = 0;
            for (int i = 0; i < 12; i++) {
                soma += Character.getNumericValue(cnpjNumerico.charAt(i)) * pesos1[i];
            }
            int resto = soma % 11;
            int digito1 = resto < 2 ? 0 : 11 - resto;

            // Calcula segundo dígito verificador
            int[] pesos2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
            soma = 0;
            for (int i = 0; i < 13; i++) {
                soma += Character.getNumericValue(cnpjNumerico.charAt(i)) * pesos2[i];
            }
            resto = soma % 11;
            int digito2 = resto < 2 ? 0 : 11 - resto;

            // Verifica os dígitos
            return Character.getNumericValue(cnpjNumerico.charAt(12)) == digito1 &&
                   Character.getNumericValue(cnpjNumerico.charAt(13)) == digito2;
        }
    }
}
