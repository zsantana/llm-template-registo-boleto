package com.boleto.bancario.dto;

import com.boleto.bancario.enums.StatusBoleto;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class BoletoResponse {
    private Long id;
    private String codigoBarras;
    private String linhaDigitavel;
    private BigDecimal valor;
    private LocalDate dataVencimento;
    private String pagadorNome;
    private String pagadorDocumento;
    private String beneficiarioNome;
    private String beneficiarioDocumento;
    private String banco;
    private String agencia;
    private String conta;
    private String nossoNumero;
    private StatusBoleto status;
    private LocalDateTime criadoEm;
    private LocalDateTime atualizadoEm;
}
