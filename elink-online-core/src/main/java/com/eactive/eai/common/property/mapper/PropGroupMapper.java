package com.eactive.eai.common.property.mapper;

import java.util.List;
import java.util.Properties;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.eactive.eai.common.property.PropGroupVO;
import com.eactive.eai.common.util.NullControl;
import com.eactive.eai.data.entity.onl.property.Prop;
import com.eactive.eai.data.entity.onl.property.PropGroup;
import com.eactive.eai.data.mapper.BaseMapperConfig;
import com.eactive.eai.data.mapper.GenericMapper;

@Mapper(config = BaseMapperConfig.class)
public interface PropGroupMapper extends GenericMapper<PropGroupVO, PropGroup> {

	@Mapping(source = "prptygroupname", target = "name")
	@Mapping(source = "prptygroupdesc", target = "description")
	@Mapping(source = "props", target = "properties")
	@Override
	PropGroupVO toVo(PropGroup entity);

	default Properties map(List<Prop> props) {
		Properties properties = new Properties();
		props.stream().forEach(p -> properties.put(p.getId().getPrptyname(), NullControl.trimSpace(p.getPrpty2val())));
		return properties;
	}

}
