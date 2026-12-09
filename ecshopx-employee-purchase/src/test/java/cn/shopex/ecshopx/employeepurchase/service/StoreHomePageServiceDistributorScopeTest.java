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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.employeepurchase.domain.StoreHomePage;
import cn.shopex.ecshopx.employeepurchase.mapper.StoreHomePageMapper;
import cn.shopex.ecshopx.wechat.service.CustomizePageService;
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

/** ECX-11686：内购模版 Admin 店铺隔离。 */
class StoreHomePageServiceDistributorScopeTest {

	private StoreHomePageMapper storeHomePageMapper;
	private CustomizePageService customizePageService;
	private StoreHomePageService service;

	@BeforeAll
	static void initTable() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), StoreHomePage.class);
	}

	@BeforeEach
	void setUp() {
		storeHomePageMapper = mock(StoreHomePageMapper.class);
		customizePageService = mock(CustomizePageService.class);
		service = new StoreHomePageService(storeHomePageMapper, customizePageService);
	}

	@Test
	void getList_distributorWithoutShop_returnsEmptyWithoutQuery() {
		Map<String, Object> out = service.getList(1L, jwt("distributor", 0), 1, 20, null);

		assertThat(out.get("total_count")).isEqualTo(0L);
		assertThat((List<?>) out.get("list")).isEmpty();
		verify(storeHomePageMapper, never()).selectPage(any(), any());
	}

	@Test
	void getList_distributorWithShop_forcesOwnDistributorPredicate() {
		Page<StoreHomePage> empty = new Page<>(1, 20);
		empty.setRecords(List.of());
		empty.setTotal(0);
		when(storeHomePageMapper.selectPage(any(), any())).thenReturn(empty);

		service.getList(1L, jwt("distributor", 129), 1, 20, "99");

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaQueryWrapper<StoreHomePage>> cap = ArgumentCaptor.forClass(LambdaQueryWrapper.class);
		verify(storeHomePageMapper).selectPage(any(), cap.capture());
		assertThat(cap.getValue().getSqlSegment()).contains("distributor_id");
		assertThat(cap.getValue().getParamNameValuePairs().values()).contains(129);
		assertThat(cap.getValue().getParamNameValuePairs().values()).doesNotContain(99);
	}

	@Test
	void createRow_distributorWithoutShop_rejected() {
		assertThatThrownBy(() -> service.createRow(1L, jwt("distributor", 0), createParams()))
				.isInstanceOf(BadRequestException.class)
				.hasMessage("请先选择店铺");
		verify(storeHomePageMapper, never()).insert(org.mockito.ArgumentMatchers.<StoreHomePage>any());
	}

	@Test
	void getById_distributorForeignShop_rejected() {
		StoreHomePage row = new StoreHomePage();
		row.setId(5L);
		row.setCompanyId(1L);
		row.setDistributorId(99);
		when(storeHomePageMapper.selectOne(any())).thenReturn(row);

		assertThatThrownBy(() -> service.getById(1L, jwt("distributor", 129), 5L))
				.isInstanceOf(ResourceException.class)
				.hasMessage("未查询到数据");
	}

	private static Map<String, Object> jwt(String operatorType, int distributorId) {
		LinkedHashMap<String, Object> m = new LinkedHashMap<>();
		m.put("operator_type", operatorType);
		m.put("distributor_id", distributorId);
		m.put("company_id", 1L);
		return m;
	}

	private static Map<String, Object> createParams() {
		LinkedHashMap<String, Object> m = new LinkedHashMap<>();
		m.put("template_name", "t");
		m.put("page_name", "n");
		m.put("page_description", "d");
		return m;
	}
}
