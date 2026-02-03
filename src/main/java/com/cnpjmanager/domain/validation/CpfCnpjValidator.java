package com.cnpjmanager.domain.validation;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Validador customizado para CPF ou CNPJ.
 * Aceita tanto CPF (11 dígitos) quanto CNPJ (14 dígitos).
 */
@Documented
@Constraint(validatedBy = CpfCnpjValidator.CpfCnpjConstraintValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface CpfCnpjValidator {
    
    String message() default "CPF/CNPJ inválido";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    class CpfCnpjConstraintValidator implements ConstraintValidator<CpfCnpjValidator, String> {

        @Override
        public boolean isValid(String documento, ConstraintValidatorContext context) {
            if (documento == null || documento.isEmpty()) {
                return true;
            }

            String docNumerico = documento.replaceAll("[^0-9]", "");

            if (docNumerico.length() == 11) {
                return isValidCpf(docNumerico);
            } else if (docNumerico.length() == 14) {
                return isValidCnpj(docNumerico);
            }

            return false;
        }

        private boolean isValidCpf(String cpf) {
            if (cpf.matches("(\\d)\\1{10}")) {
                return false;
            }

            int[] pesos1 = {10, 9, 8, 7, 6, 5, 4, 3, 2};
            int soma = 0;
            for (int i = 0; i < 9; i++) {
                soma += Character.getNumericValue(cpf.charAt(i)) * pesos1[i];
            }
            int resto = (soma * 10) % 11;
            int digito1 = resto == 10 ? 0 : resto;

            int[] pesos2 = {11, 10, 9, 8, 7, 6, 5, 4, 3, 2};
            soma = 0;
            for (int i = 0; i < 10; i++) {
                soma += Character.getNumericValue(cpf.charAt(i)) * pesos2[i];
            }
            resto = (soma * 10) % 11;
            int digito2 = resto == 10 ? 0 : resto;

            return Character.getNumericValue(cpf.charAt(9)) == digito1 &&
                   Character.getNumericValue(cpf.charAt(10)) == digito2;
        }

        private boolean isValidCnpj(String cnpj) {
            if (cnpj.matches("(\\d)\\1{13}")) {
                return false;
            }

            int[] pesos1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
            int soma = 0;
            for (int i = 0; i < 12; i++) {
                soma += Character.getNumericValue(cnpj.charAt(i)) * pesos1[i];
            }
            int resto = soma % 11;
            int digito1 = resto < 2 ? 0 : 11 - resto;

            int[] pesos2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
            soma = 0;
            for (int i = 0; i < 13; i++) {
                soma += Character.getNumericValue(cnpj.charAt(i)) * pesos2[i];
            }
            resto = soma % 11;
            int digito2 = resto < 2 ? 0 : 11 - resto;

            return Character.getNumericValue(cnpj.charAt(12)) == digito1 &&
                   Character.getNumericValue(cnpj.charAt(13)) == digito2;
        }
    }
}
