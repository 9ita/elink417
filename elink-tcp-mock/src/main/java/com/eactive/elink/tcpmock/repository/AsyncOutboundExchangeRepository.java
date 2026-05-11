package com.eactive.elink.tcpmock.repository;

import com.eactive.elink.tcpmock.entity.AsyncOutboundExchangeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AsyncOutboundExchangeRepository extends JpaRepository<AsyncOutboundExchangeEntity, Long> {

	Optional<AsyncOutboundExchangeEntity> findByCorrelationId(String correlationId);

	List<AsyncOutboundExchangeEntity> findTop50ByOrderByCreatedAtDesc();
}
