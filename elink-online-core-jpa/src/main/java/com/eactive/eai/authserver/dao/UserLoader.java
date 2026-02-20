package com.eactive.eai.authserver.dao;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.authserver.UserEntity;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class UserLoader extends AbstractDataLoader<UserEntity, String, UserLoaderRepository> {

}
