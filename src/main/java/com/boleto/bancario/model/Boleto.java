package com.boleto.bancario.model;

import com.boleto.bancario.enums.StatusBoleto;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "boletos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Boleto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 48)
    private String codigoBarras;

    @Column(nullable = false, length = 47)
    private String linhaDigitavel;

    @Column(nullable = false)
    private BigDecimal valor;

    @Column(nullable = false)
    private LocalDate dataVencimento;

    @Column(nullable = false)
    private String pagadorNome;

    @Column(nullable = false, length = 14)
    private String pagadorDocumento; // CPF ou CNPJ

    @Column(nullable = false)
    private String beneficiarioNome;

    @Column(nullable = false, length = 14)
    private String beneficiarioDocumento;

    @Column(nullable = false)
    private String banco;

    @Column(nullable = false)
    private String agencia;

    @Column(nullable = false)
    private String conta;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusBoleto status;

    private String nossoNumero;

    @Column(updatable = false)
    private LocalDateTime criadoEm;

    private LocalDateTime atualizadoEm;

    @PrePersist
    protected void onCreate() {
        criadoEm = LocalDateTime.now();
        atualizadoEm = LocalDateTime.now();
        if (status == null) status = StatusBoleto.PENDENTE;
    }

    @PreUpdate
    protected void onUpdate() {
        atualizadoEm = LocalDateTime.now();
    }
}
