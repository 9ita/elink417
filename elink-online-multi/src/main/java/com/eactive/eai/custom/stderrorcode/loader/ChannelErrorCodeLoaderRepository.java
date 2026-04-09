package com.eactive.eai.custom.stderrorcode.loader;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.eactive.eai.data.entity.custom.stderrorcode.ChannelErrorCode;
import com.eactive.eai.data.jpa.BaseRepository;

public interface ChannelErrorCodeLoaderRepository extends BaseRepository<ChannelErrorCode, String> {

	@Query("select c from ChannelErrorCode c where c.ERR_TLG_LAN_DSCD = 'KOR' and c.ERR_CD_US_YN = 'Y' and c.ERR_CD_APL_DT <= :pNow and c.DEL_YN = 'N' order by c.STD_ERR_CD")
	List<ChannelErrorCode> selectAll(@Param("pNow") String now);
}
