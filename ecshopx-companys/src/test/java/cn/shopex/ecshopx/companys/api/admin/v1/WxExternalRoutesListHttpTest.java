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

package cn.shopex.ecshopx.companys.api.admin.v1;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.common.mybatis.metadata.MpMetadataAnnotationHandler;
import cn.shopex.ecshopx.common.web.FlexibleBodyMethodArgumentResolver;
import cn.shopex.ecshopx.companys.config.CompanysAdminV1ExceptionAdvice;
import cn.shopex.ecshopx.companys.domain.WxExternalConfig;
import cn.shopex.ecshopx.companys.domain.WxExternalRoutes;
import cn.shopex.ecshopx.companys.mapper.WxExternalRoutesMapper;
import cn.shopex.ecshopx.companys.service.wxexternalroutes.WxExternalRoutesCreateService;
import cn.shopex.ecshopx.companys.service.wxexternalroutes.WxExternalRoutesDeleteService;
import cn.shopex.ecshopx.companys.service.wxexternalroutes.WxExternalRoutesListService;
import cn.shopex.ecshopx.companys.service.wxexternalroutes.WxExternalRoutesUpdateService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.toolkit.GlobalConfigUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class WxExternalRoutesListHttpTest {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		Configuration configuration = new MybatisConfiguration();
		GlobalConfigUtils.getGlobalConfig(configuration).setAnnotationHandler(new MpMetadataAnnotationHandler());
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(configuration, ""), WxExternalRoutes.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(configuration, ""), WxExternalConfig.class);
	}

	@Test
	@DisplayName("GET /api/v1/wxexternalroutes/list：缺 wx_external_config_id 返回 422 配置ID必填；传入有效配置ID返回 total_count 与 list")
	void listRequiresConfigIdAndReturnsTotalCountAndList() throws Exception {
		WxExternalRoutesMapper routesMapper = Mockito.mock(WxExternalRoutesMapper.class);
		Mockito.when(routesMapper.selectCount(Mockito.any())).thenReturn(0L);

		WxExternalRoutesController controller =
				new WxExternalRoutesController(
						new WxExternalRoutesListService(routesMapper),
						Mockito.mock(WxExternalRoutesCreateService.class),
						Mockito.mock(WxExternalRoutesUpdateService.class),
						new WxExternalRoutesDeleteService(routesMapper));
		MockMvc mockMvc =
				MockMvcBuilders.standaloneSetup(controller)
						.setControllerAdvice(new CompanysAdminV1ExceptionAdvice())
						.setCustomArgumentResolvers(new FlexibleBodyMethodArgumentResolver(new ObjectMapper(), null))
						.build();

		mockMvc.perform(
						get("/api/v1/wxexternalroutes/list")
								.param("page", "1")
								.param("page_size", "10")
								.requestAttr(OPERATOR_JWT_USER_DATA, Map.of("company_id", 38L)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.status_code").value(422))
				.andExpect(jsonPath("$.data.message").value("配置ID必填"));

		mockMvc.perform(
						get("/api/v1/wxexternalroutes/list")
								.param("page", "1")
								.param("page_size", "10")
								.param("wx_external_config_id", "5")
								.requestAttr(OPERATOR_JWT_USER_DATA, Map.of("company_id", 38L)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.data.total_count").value(0))
				.andExpect(jsonPath("$.data.list").isArray());
	}

	@Test
	@DisplayName("GET /api/v1/wxexternalroutes/list：有数据时返回 8 键行（时间字符串 + 字符串 ID），route_name 走精确匹配")
	@SuppressWarnings("unchecked")
	void listReturnsFormattedRowsAndExactRouteNameMatch() throws Exception {
		WxExternalRoutesMapper routesMapper = Mockito.mock(WxExternalRoutesMapper.class);
		Mockito.when(routesMapper.selectCount(Mockito.any())).thenReturn(1L);
		Mockito.doAnswer(
						inv -> {
							IPage<WxExternalRoutes> page = inv.getArgument(0);
							WxExternalRoutes row = new WxExternalRoutes();
							row.setWxExternalRoutesId(12L);
							row.setCompanyId(127L);
							row.setWxExternalConfigId(5L);
							row.setRouteName("商品详情");
							row.setRouteInfo("pages/item/espier-detail");
							row.setRouteDesc("详情页");
							row.setCreatedAt(LocalDateTime.of(2026, 12, 21, 10, 30, 5));
							row.setUpdatedAt(LocalDateTime.of(2026, 12, 21, 11, 0, 0));
							page.setRecords(List.of(row));
							return page;
						})
				.when(routesMapper)
				.selectPage(Mockito.any(), Mockito.any());

		WxExternalRoutesController controller =
				new WxExternalRoutesController(
						new WxExternalRoutesListService(routesMapper),
						Mockito.mock(WxExternalRoutesCreateService.class),
						Mockito.mock(WxExternalRoutesUpdateService.class),
						new WxExternalRoutesDeleteService(routesMapper));
		MockMvc mockMvc =
				MockMvcBuilders.standaloneSetup(controller)
						.setControllerAdvice(new CompanysAdminV1ExceptionAdvice())
						.build();

		mockMvc.perform(
						get("/api/v1/wxexternalroutes/list")
								.param("page", "1")
								.param("page_size", "10")
								.param("wx_external_config_id", "5")
								.param("route_name", "商品详情")
								.requestAttr(OPERATOR_JWT_USER_DATA, Map.of("company_id", 127L)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.data.total_count").value(1))
				.andExpect(jsonPath("$.data.list[0].wx_external_routes_id").value("12"))
				.andExpect(jsonPath("$.data.list[0].company_id").value("127"))
				.andExpect(jsonPath("$.data.list[0].wx_external_config_id").value("5"))
				.andExpect(jsonPath("$.data.list[0].route_name").value("商品详情"))
				.andExpect(jsonPath("$.data.list[0].route_info").value("pages/item/espier-detail"))
				.andExpect(jsonPath("$.data.list[0].route_desc").value("详情页"))
				.andExpect(jsonPath("$.data.list[0].created_at").value("2026-12-21 10:30:05"))
				.andExpect(jsonPath("$.data.list[0].updated_at").value("2026-12-21 11:00:00"));

		ArgumentCaptor<LambdaQueryWrapper<WxExternalRoutes>> captor =
				ArgumentCaptor.forClass(LambdaQueryWrapper.class);
		Mockito.verify(routesMapper).selectCount(captor.capture());
		String sql = captor.getValue().getTargetSql();
		assertThat(sql).contains("company_id = ?").contains("wx_external_config_id = ?").contains("route_name = ?");
		assertThat(sql).doesNotContainIgnoringCase("LIKE");
		assertThat(sql).containsIgnoringCase("ORDER BY created_at DESC");
	}
}
