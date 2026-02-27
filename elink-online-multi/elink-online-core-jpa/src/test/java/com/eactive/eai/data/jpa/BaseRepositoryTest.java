package com.eactive.eai.data.jpa;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.domain.Sort.Order;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;

import com.eactive.eai.data.entity.onl.adapter.AdapterGroup;
import com.eactive.eai.data.entity.onl.adapter.QAdapterGroup;
import com.querydsl.core.types.OrderSpecifier;

@DataJpaTest
@ContextConfiguration(classes = BaseRepositoryTest.class)
@ComponentScan("com.eactive.eai.data")
@EntityScan("com.eactive.eai.data.entity.onl.adapter")
@EnableJpaRepositories(repositoryBaseClass = BaseRepositoryImpl.class, basePackages = { "com.eactive.eai.data" })
class BaseRepositoryTest {

	@PersistenceContext
	EntityManager em;

	@Test
	void testGetSortedOrder() {
		// given
		BaseRepository<AdapterGroup, String> b = new BaseRepositoryImpl<>(AdapterGroup.class, em);
		Sort originalSort = Sort
				.by(new Order(Direction.DESC, "adptrbzwkgroupname"), new Order(Direction.DESC, "adptrbzwkgroupdesc"));

		OrderSpecifier<?>[] orders = b.sortToOrderSpecifiers(QAdapterGroup.adapterGroup, originalSort);
		System.out.println(orders);

		// when
		Sort newSort = b.orderSpecifiersToSort(orders);

		System.out.println(newSort);

		// Sort 객체에 포함된 모든 정렬 조건이 올바른 순서로 있는지 확인
		Assertions
				.assertThat(newSort)
				.isNotNull()
				.containsExactly(new Sort.Order(Sort.Direction.DESC, "adptrbzwkgroupname"),
						new Sort.Order(Sort.Direction.DESC, "adptrbzwkgroupdesc"));

	}

}
