package com.cnpjmanager.cnpj.dto;

import com.cnpjmanager.domain.enums.RegimeTributario;
import com.cnpjmanager.domain.enums.TipoCnpj;
import com.cnpjmanager.domain.validation.CnpjValidator;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * DTO para criação/atualização de CNPJ.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CnpjRequest {

    @NotBlank(message = "Razão social é obrigatória")
    @Size(max = 200, message = "Razão social deve ter no máximo 200 caracteres")
    private String razaoSocial;

    @Size(max = 200, message = "Nome fantasia deve ter no máximo 200 caracteres")
    private String nomeFantasia;

    @NotBlank(message = "CNPJ é obrigatório")
    @CnpjValidator
    private String cnpj;

    @NotNull(message = "Tipo de CNPJ é obrigatório")
    private TipoCnpj tipoCnpj;

    @NotNull(message = "Regime tributário é obrigatório")
    private RegimeTributario regimeTributario;

    private LocalDate dataAbertura;
}
