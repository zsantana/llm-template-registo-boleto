package com.boleto.bancario.repository;

import com.boleto.bancario.enums.StatusBoleto;
import com.boleto.bancario.model.Boleto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BoletoRepository extends JpaRepository<Boleto, Long> {
    Optional<Boleto> findByCodigoBarras(String codigoBarras);
    List<Boleto> findByPagadorDocumento(String documento);
    List<Boleto> findByBeneficiarioDocumento(String documento);
    List<Boleto> findByStatus(StatusBoleto status);
}
