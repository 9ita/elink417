package com.eactive.eai.authserver.dao;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.authserver.UserEntity;
import com.eactive.eai.data.jpa.BaseRepository;

interface UserLoaderRepository extends DataLoaderRepository<UserEntity>, BaseRepository<UserEntity, String> {

}
