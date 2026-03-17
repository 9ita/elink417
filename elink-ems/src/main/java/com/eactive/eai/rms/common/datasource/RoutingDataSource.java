package com.eactive.eai.rms.common.datasource;

import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;
/**

@formatter:off
@startuml
class RoutingDataSource [[java:com.eactive.eai.rms.common.datasource.RoutingDataSource]] {
    -currentTenantIdentifierResolver: CurrentTenantIdentifierResolver
    +RoutingDataSource(currentTenantIdentifierResolver: CurrentTenantIdentifierResolver)
    #determineCurrentLookupKey(): Object
}
abstract class AbstractRoutingDataSource {
}
AbstractRoutingDataSource <|-- RoutingDataSource

class RoutingDataSourceTenantIdentifierResolver [[java:com.eactive.eai.rms.common.datasource.RoutingDataSourceTenantIdentifierResolver]] {
    +resolveCurrentTenantIdentifier(): String
    +validateExistingCurrentSessions(): boolean
}
interface CurrentTenantIdentifierResolver {
}
CurrentTenantIdentifierResolver <|.. RoutingDataSourceTenantIdentifierResolver

class DataSourceContextHolder [[java:com.eactive.eai.rms.common.datasource.DataSourceContextHolder]] {
    -{static} contextHolder: ThreadLocal<DataSourceType>
    +{static} setDataSourceType(dataSourceType: DataSourceType): void
    +{static} getDataSourceType(): DataSourceType
    +{static} clearDataSourceType(): void
    +{static} getDataSourceType(request: HttpServletRequest): DataSourceType
    +{static} getRender(request: HttpServletRequest): List<String>
}

RoutingDataSource ..> RoutingDataSourceTenantIdentifierResolver : resolveCurrentTenantIdentifier()
DataSourceContextHolder <.up. RoutingDataSourceTenantIdentifierResolver : contextHolder

interface DataService {
    +doService()
}

DataService .right.> RoutingDataSource : start trasaction 

@enduml
@formatter:on

 */
public class RoutingDataSource extends AbstractRoutingDataSource {

	private CurrentTenantIdentifierResolver currentTenantIdentifierResolver;

	@Autowired
	public RoutingDataSource(CurrentTenantIdentifierResolver currentTenantIdentifierResolver) {
		this.currentTenantIdentifierResolver = currentTenantIdentifierResolver;
	}

	@Override
	protected Object determineCurrentLookupKey() {
		return currentTenantIdentifierResolver.resolveCurrentTenantIdentifier();
	}

	@Override
	public String toString() {
		return new StringBuilder()
				.append(super.toString())
				.append(":[")
				.append(DataSourceContextHolder.getDataSourceType())
				.append("]")
				.toString();
	}

}
