package com.boleto.bancario.service;

import com.boleto.bancario.dto.BoletoRequest;
import com.boleto.bancario.dto.BoletoResponse;
import com.boleto.bancario.enums.StatusBoleto;
import com.boleto.bancario.exception.BoletoJaRegistradoException;
import com.boleto.bancario.exception.BoletoNotFoundException;
import com.boleto.bancario.model.Boleto;
import com.boleto.bancario.repository.BoletoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class BoletoService {

    private final BoletoRepository repository;

    @Transactional
    public BoletoResponse registrar(BoletoRequest request) {
        String nossoNumero = gerarNossoNumero();
        String codigoBarras = gerarCodigoBarras(request, nossoNumero);

        repository.findByCodigoBarras(codigoBarras).ifPresent(b -> {
            throw new BoletoJaRegistradoException("Boleto com código de barras já registrado: " + codigoBarras);
        });

        Boleto boleto = Boleto.builder()
                .codigoBarras(codigoBarras)
                .linhaDigitavel(gerarLinhaDigitavel(codigoBarras))
                .valor(request.getValor())
                .dataVencimento(request.getDataVencimento())
                .pagadorNome(request.getPagadorNome())
                .pagadorDocumento(request.getPagadorDocumento())
                .beneficiarioNome(request.getBeneficiarioNome())
                .beneficiarioDocumento(request.getBeneficiarioDocumento())
                .banco(request.getBanco())
                .agencia(request.getAgencia())
                .conta(request.getConta())
                .nossoNumero(nossoNumero)
                .status(StatusBoleto.REGISTRADO)
                .build();

        return toResponse(repository.save(boleto));
    }

    public BoletoResponse buscarPorId(Long id) {
        return toResponse(findOrThrow(id));
    }

    public BoletoResponse buscarPorCodigoBarras(String codigoBarras) {
        return toResponse(repository.findByCodigoBarras(codigoBarras)
                .orElseThrow(() -> new BoletoNotFoundException("Boleto não encontrado: " + codigoBarras)));
    }

    public List<BoletoResponse> listarTodos() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public List<BoletoResponse> listarPorStatus(StatusBoleto status) {
        return repository.findByStatus(status).stream().map(this::toResponse).toList();
    }

    public List<BoletoResponse> listarPorPagador(String documento) {
        return repository.findByPagadorDocumento(documento).stream().map(this::toResponse).toList();
    }

    @Transactional
    public BoletoResponse baixar(Long id) {
        Boleto boleto = findOrThrow(id);
        validarTransicao(boleto.getStatus(), StatusBoleto.PAGO);
        boleto.setStatus(StatusBoleto.PAGO);
        return toResponse(repository.save(boleto));
    }

    @Transactional
    public BoletoResponse cancelar(Long id) {
        Boleto boleto = findOrThrow(id);
        validarTransicao(boleto.getStatus(), StatusBoleto.CANCELADO);
        boleto.setStatus(StatusBoleto.CANCELADO);
        return toResponse(repository.save(boleto));
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private Boleto findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new BoletoNotFoundException("Boleto não encontrado com id: " + id));
    }

    private void validarTransicao(StatusBoleto atual, StatusBoleto destino) {
        if (atual == StatusBoleto.CANCELADO || atual == StatusBoleto.PAGO) {
            throw new IllegalStateException("Boleto com status " + atual + " não pode ser alterado para " + destino);
        }
    }

    private String gerarNossoNumero() {
        return String.format("%010d", new Random().nextLong(9_999_999_999L));
    }

    private String gerarCodigoBarras(BoletoRequest req, String nossoNumero) {
        // Formato simplificado para demonstração
        String banco = req.getBanco().replaceAll("\\D", "").substring(0, Math.min(3, req.getBanco().replaceAll("\\D", "").length()));
        String valorFmt = String.format("%013.0f", req.getValor().multiply(java.math.BigDecimal.valueOf(100)));
        String vencFmt = req.getDataVencimento().toString().replace("-", "");
        String base = banco + "9" + valorFmt + nossoNumero + vencFmt;
        return base.substring(0, Math.min(44, base.length())).formatted();
    }

    private String gerarLinhaDigitavel(String codigoBarras) {
        // Representação simplificada (não calcula dígito verificador real)
        if (codigoBarras.length() < 44) return codigoBarras;
        return codigoBarras.substring(0, 10) + "." + codigoBarras.substring(10, 20) + " " +
               codigoBarras.substring(20, 30) + "." + codigoBarras.substring(30, 40) + " " +
               codigoBarras.substring(40, 44);
    }

    private BoletoResponse toResponse(Boleto b) {
        return BoletoResponse.builder()
                .id(b.getId())
                .codigoBarras(b.getCodigoBarras())
                .linhaDigitavel(b.getLinhaDigitavel())
                .valor(b.getValor())
                .dataVencimento(b.getDataVencimento())
                .pagadorNome(b.getPagadorNome())
                .pagadorDocumento(b.getPagadorDocumento())
                .beneficiarioNome(b.getBeneficiarioNome())
                .beneficiarioDocumento(b.getBeneficiarioDocumento())
                .banco(b.getBanco())
                .agencia(b.getAgencia())
                .conta(b.getConta())
                .nossoNumero(b.getNossoNumero())
                .status(b.getStatus())
                .criadoEm(b.getCriadoEm())
                .atualizadoEm(b.getAtualizadoEm())
                .build();
    }
}
