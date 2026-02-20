package com.eactive.eai.common.property.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.property.Prop;
import com.eactive.eai.data.entity.onl.property.PropId;
import com.eactive.eai.data.jpa.BaseRepository;

interface PropLoaderRepository extends DataLoaderRepository<Prop>, BaseRepository<Prop, PropId> {

}
