package com.eactive.eai.common.unifbwk.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.unifbwk.UnifBwkTp;
import com.eactive.eai.data.jpa.BaseRepository;

interface UnifBwkTpLoaderRepository extends DataLoaderRepository<UnifBwkTp>, BaseRepository<UnifBwkTp, String> {

	int countByEaibzwkdstcdAndInputdstcd(String eaiBzwkDstcd, String inputDstCd);

}
