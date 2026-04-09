package com.eactive.eai.rms.data.entity.onl.adapter;

import java.util.List;

import org.springframework.data.domain.Sort;

import com.eactive.eai.data.entity.onl.adapter.AdapterGroup;
import com.eactive.eai.data.jpa.BaseRepository;

public interface AdapterGroupEMSRepository extends BaseRepository<AdapterGroup, String> {

	List<AdapterGroup> findByAdptrcd(String adptrcd, Sort by);

}
