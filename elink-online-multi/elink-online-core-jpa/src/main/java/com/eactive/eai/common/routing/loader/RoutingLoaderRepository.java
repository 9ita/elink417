package com.eactive.eai.common.routing.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.routing.Routing;
import com.eactive.eai.data.jpa.BaseRepository;

interface RoutingLoaderRepository extends BaseRepository<Routing, String>, DataLoaderRepository<Routing> {

}