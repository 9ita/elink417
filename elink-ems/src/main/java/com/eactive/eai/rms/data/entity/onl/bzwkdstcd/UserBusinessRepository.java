package com.eactive.eai.rms.data.entity.onl.bzwkdstcd;

import java.util.List;

import com.eactive.eai.data.jpa.BaseRepository;

public interface UserBusinessRepository extends BaseRepository<UserBusiness, UserBusinessId> {

	List<UserBusiness> findByIdUserId(String userId);

}
