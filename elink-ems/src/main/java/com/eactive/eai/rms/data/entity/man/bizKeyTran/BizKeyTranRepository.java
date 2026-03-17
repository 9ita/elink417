package com.eactive.eai.rms.data.entity.man.bizKeyTran;

import com.eactive.eai.data.jpa.BaseRepository;
import com.eactive.eai.rms.data.EMSDataSource;

@EMSDataSource
public interface BizKeyTranRepository extends BaseRepository<BizKeyTran, String> {

	String findApcodeByEaibzwkdstcd(String eaiBzwkDstcd);

}
