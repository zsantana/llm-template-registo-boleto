package com.boleto.bancario.controller;

import com.boleto.bancario.dto.BoletoRequest;
import com.boleto.bancario.dto.BoletoResponse;
import com.boleto.bancario.enums.StatusBoleto;
import com.boleto.bancario.service.BoletoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/boletos")
@RequiredArgsConstructor
public class BoletoController {

    private final BoletoService service;

    @PostMapping
    public ResponseEntity<BoletoResponse> registrar(@Valid @RequestBody BoletoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BoletoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/codigo-barras/{codigoBarras}")
    public ResponseEntity<BoletoResponse> buscarPorCodigoBarras(@PathVariable String codigoBarras) {
        return ResponseEntity.ok(service.buscarPorCodigoBarras(codigoBarras));
    }

    @GetMapping
    public ResponseEntity<List<BoletoResponse>> listar(
            @RequestParam(required = false) StatusBoleto status,
            @RequestParam(required = false) String pagadorDocumento) {

        if (status != null) return ResponseEntity.ok(service.listarPorStatus(status));
        if (pagadorDocumento != null) return ResponseEntity.ok(service.listarPorPagador(pagadorDocumento));
        return ResponseEntity.ok(service.listarTodos());
    }

    @PatchMapping("/{id}/baixar")
    public ResponseEntity<BoletoResponse> baixar(@PathVariable Long id) {
        return ResponseEntity.ok(service.baixar(id));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<BoletoResponse> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(service.cancelar(id));
    }
}
