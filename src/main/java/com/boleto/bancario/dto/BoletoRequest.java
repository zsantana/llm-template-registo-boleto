package com.boleto.bancario.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class BoletoRequest {

    @NotBlank(message = "Nome do pagador é obrigatório")
    private String pagadorNome;

    @NotBlank(message = "Documento do pagador é obrigatório")
    @Pattern(regexp = "\\d{11}|\\d{14}", message = "Documento deve ter 11 (CPF) ou 14 (CNPJ) dígitos")
    private String pagadorDocumento;

    @NotBlank(message = "Nome do beneficiário é obrigatório")
    private String beneficiarioNome;

    @NotBlank(message = "Documento do beneficiário é obrigatório")
    @Pattern(regexp = "\\d{11}|\\d{14}", message = "Documento deve ter 11 (CPF) ou 14 (CNPJ) dígitos")
    private String beneficiarioDocumento;

    @NotNull(message = "Valor é obrigatório")
    @DecimalMin(value = "0.01", message = "Valor mínimo é R$ 0,01")
    private BigDecimal valor;

    @NotNull(message = "Data de vencimento é obrigatória")
    @Future(message = "Data de vencimento deve ser futura")
    private LocalDate dataVencimento;

    @NotBlank(message = "Banco é obrigatório")
    private String banco;

    @NotBlank(message = "Agência é obrigatória")
    private String agencia;

    @NotBlank(message = "Conta é obrigatória")
    private String conta;
}
