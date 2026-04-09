package com.eactive.eai.custom.stderrorcode.loader;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.eactive.eai.data.entity.custom.stderrorcode.StdErrorCode;
import com.eactive.eai.data.jpa.BaseRepository;

public interface StdErrorCodeLoaderRepository extends BaseRepository<StdErrorCode, String> {

	@Query("select s from StdErrorCode s where s.STD_ERR_CD_YN = 'Y' and s.ERR_TLG_LAN_DSCD = 'KOR' and s.ERR_CD_US_YN = 'Y' and s.ERR_CD_APL_DT <= :pNow and s.DEL_YN = 'N' order by s.ERR_CD")
	List<StdErrorCode> selectAll(@Param("pNow") String now);
}
