package com.eactive.eai.authserver.dao;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.authserver.ClientEntity;
import com.eactive.eai.data.jpa.BaseRepository;

interface ClientLoaderRepository extends DataLoaderRepository<ClientEntity>, BaseRepository<ClientEntity, String> {

}
