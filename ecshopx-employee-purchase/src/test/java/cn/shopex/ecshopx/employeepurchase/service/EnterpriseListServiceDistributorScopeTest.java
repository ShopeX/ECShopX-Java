/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.employeepurchase.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.distribution.service.DistributorEmployeeListLookupService;
import cn.shopex.ecshopx.distribution.service.DistributorSelfMetaService;
import cn.shopex.ecshopx.employeepurchase.domain.Enterprises;
import cn.shopex.ecshopx.employeepurchase.mapper.EnterpriseEmailBoxMapper;
import cn.shopex.ecshopx.employeepurchase.mapper.EnterprisesMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.redis.core.StringRedisTemplate;

/** ECX-11686：企业列表店铺隔离。 */
class EnterpriseListServiceDistributorScopeTest {

	private EnterprisesMapper enterprisesMapper;
	private EnterpriseListService service;

	@BeforeAll
	static void initTable() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), Enterprises.class);
	}

	@BeforeEach
	void setUp() {
		enterprisesMapper = mock(EnterprisesMapper.class);
		service =
				new EnterpriseListService(
						enterprisesMapper,
						mock(EnterpriseEmailBoxMapper.class),
						mock(DistributorEmployeeListLookupService.class),
						mock(DistributorSelfMetaService.class),
						mock(StringRedisTemplate.class));
	}

	@Test
	void getEnterprisesList_distributorWithoutShop_returnsEmptyWithoutQuery() {
		Map<String, Object> out =
				service.getEnterprisesList(
						1, 20, null, null, null, null, false, null, null, false, null, jwt("distributor", 0));
		assertThat(out.get("total_count")).isEqualTo(0L);
		assertThat((List<?>) out.get("list")).isEmpty();
		verify(enterprisesMapper, never()).selectPage(any(), any());
	}

	@Test
	void getEnterprisesList_distributorWithShop_forcesOwnShop() {
		Page<Enterprises> empty = new Page<>(1, 20);
		empty.setRecords(List.of());
		empty.setTotal(0);
		when(enterprisesMapper.selectPage(any(), any())).thenReturn(empty);

		service.getEnterprisesList(
				1, 20, null, null, null, "99", false, null, null, false, null, jwt("distributor", 129));

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaQueryWrapper<Enterprises>> cap = ArgumentCaptor.forClass(LambdaQueryWrapper.class);
		verify(enterprisesMapper).selectPage(any(), cap.capture());
		assertThat(cap.getValue().getSqlSegment()).contains("distributor_id");
		assertThat(cap.getValue().getCustomSqlSegment()).doesNotContain("99");
	}

	private static Map<String, Object> jwt(String type, int distributorId) {
		LinkedHashMap<String, Object> m = new LinkedHashMap<>();
		m.put("operator_type", type);
		m.put("distributor_id", distributorId);
		m.put("company_id", 1L);
		return m;
	}
}
