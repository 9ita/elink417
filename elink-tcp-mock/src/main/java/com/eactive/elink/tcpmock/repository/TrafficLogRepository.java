package com.eactive.elink.tcpmock.repository;

import com.eactive.elink.tcpmock.entity.TrafficLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrafficLogRepository extends JpaRepository<TrafficLogEntity, Long> {

	List<TrafficLogEntity> findTop200ByOrderByCreatedAtDesc();
}
