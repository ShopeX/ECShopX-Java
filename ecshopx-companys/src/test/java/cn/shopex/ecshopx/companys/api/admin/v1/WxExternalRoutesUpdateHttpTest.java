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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.common.mybatis.metadata.MpMetadataAnnotationHandler;
import cn.shopex.ecshopx.common.web.FlexibleBodyMethodArgumentResolver;
import cn.shopex.ecshopx.companys.config.CompanysAdminV1ExceptionAdvice;
import cn.shopex.ecshopx.companys.domain.WxExternalConfig;
import cn.shopex.ecshopx.companys.domain.WxExternalRoutes;
import cn.shopex.ecshopx.companys.mapper.WxExternalConfigMapper;
import cn.shopex.ecshopx.companys.mapper.WxExternalRoutesMapper;
import cn.shopex.ecshopx.companys.service.wxexternalroutes.WxExternalRoutesCreateService;
import cn.shopex.ecshopx.companys.service.wxexternalroutes.WxExternalRoutesDeleteService;
import cn.shopex.ecshopx.companys.service.wxexternalroutes.WxExternalRoutesListService;
import cn.shopex.ecshopx.companys.service.wxexternalroutes.WxExternalRoutesUpdateService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.toolkit.GlobalConfigUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class WxExternalRoutesUpdateHttpTest {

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
	@DisplayName("PUT /api/v1/wxexternalroutes/update/{id}：必填缺失、查无数据、路径重复均返回 422")
	void updateValidatesRequiredNotFoundAndDuplicate() throws Exception {
		WxExternalRoutesMapper routesMapper = Mockito.mock(WxExternalRoutesMapper.class);
		WxExternalConfigMapper configMapper = Mockito.mock(WxExternalConfigMapper.class);
		WxExternalRoutesController controller =
				new WxExternalRoutesController(
						new WxExternalRoutesListService(routesMapper),
						new WxExternalRoutesCreateService(routesMapper, configMapper),
						new WxExternalRoutesUpdateService(routesMapper),
						new WxExternalRoutesDeleteService(routesMapper));
		MockMvc mockMvc =
				MockMvcBuilders.standaloneSetup(controller)
						.setControllerAdvice(new CompanysAdminV1ExceptionAdvice())
						.setCustomArgumentResolvers(new FlexibleBodyMethodArgumentResolver(new ObjectMapper(), null))
						.build();

		mockMvc.perform(
						put("/api/v1/wxexternalroutes/update/ ")
								.contentType(MediaType.APPLICATION_JSON)
								.content("{\"route_name\":\"首页\",\"route_info\":\"pages/index/index\"}")
								.requestAttr(OPERATOR_JWT_USER_DATA, Map.of("company_id", 127L)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.status_code").value(422))
				.andExpect(jsonPath("$.data.message").value("请填写路径ID"));

		mockMvc.perform(
						put("/api/v1/wxexternalroutes/update/12")
								.contentType(MediaType.APPLICATION_JSON)
								.content("{\"wx_external_routes_id\":12,\"route_info\":\"pages/index/index\"}")
								.requestAttr(OPERATOR_JWT_USER_DATA, Map.of("company_id", 127L)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.status_code").value(422))
				.andExpect(jsonPath("$.data.message").value("请填写页面名称"));

		mockMvc.perform(
						put("/api/v1/wxexternalroutes/update/12")
								.contentType(MediaType.APPLICATION_JSON)
								.content("{\"wx_external_routes_id\":12,\"route_name\":\"首页\"}")
								.requestAttr(OPERATOR_JWT_USER_DATA, Map.of("company_id", 127L)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.status_code").value(422))
				.andExpect(jsonPath("$.data.message").value("请填写小程序路径"));

		Mockito.when(routesMapper.selectOne(Mockito.any())).thenReturn(null);
		mockMvc.perform(
						put("/api/v1/wxexternalroutes/update/12")
								.contentType(MediaType.APPLICATION_JSON)
								.content("{\"wx_external_routes_id\":12,\"wx_external_config_id\":5,\"route_name\":\"首页\",\"route_info\":\"pages/index/index\"}")
								.requestAttr(OPERATOR_JWT_USER_DATA, Map.of("company_id", 127L)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.status_code").value(422))
				.andExpect(jsonPath("$.data.message").value("未查询到更新数据"));

		WxExternalRoutes current = new WxExternalRoutes();
		current.setWxExternalRoutesId(12L);
		current.setCompanyId(127L);
		current.setWxExternalConfigId(5L);
		Mockito.when(routesMapper.selectOne(Mockito.any())).thenReturn(current);
		Mockito.when(routesMapper.selectCount(Mockito.any())).thenReturn(1L);

		mockMvc.perform(
						put("/api/v1/wxexternalroutes/update/12")
								.contentType(MediaType.APPLICATION_JSON)
								.content("{\"wx_external_routes_id\":12,\"wx_external_config_id\":5,\"route_name\":\"首页\",\"route_info\":\"pages/other/index\"}")
								.requestAttr(OPERATOR_JWT_USER_DATA, Map.of("company_id", 127L)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.status_code").value(422))
				.andExpect(jsonPath("$.data.message").value("路径已存在"));
	}

	@Test
	@DisplayName("PUT /api/v1/wxexternalroutes/update/{id}：body 缺 wx_external_routes_id 时回退 path，成功返回 8 键 Carbon 回显")
	void updateFallsBackToPathIdAndReturnsUpdatedPayload() throws Exception {
		WxExternalRoutesMapper routesMapper = Mockito.mock(WxExternalRoutesMapper.class);
		WxExternalConfigMapper configMapper = Mockito.mock(WxExternalConfigMapper.class);

		WxExternalRoutes current = new WxExternalRoutes();
		current.setWxExternalRoutesId(12L);
		current.setCompanyId(127L);
		current.setWxExternalConfigId(5L);
		current.setRouteName("旧首页");
		current.setRouteInfo("pages/old/index");
		current.setRouteDesc("原描述");
		current.setCreatedAt(LocalDateTime.of(2026, 12, 20, 9, 0, 0));
		current.setUpdatedAt(LocalDateTime.of(2026, 12, 20, 9, 0, 0));

		WxExternalRoutes refreshed = new WxExternalRoutes();
		refreshed.setWxExternalRoutesId(12L);
		refreshed.setCompanyId(127L);
		refreshed.setWxExternalConfigId(5L);
		refreshed.setRouteName("新首页");
		refreshed.setRouteInfo("pages/new/index");
		refreshed.setRouteDesc("原描述");
		refreshed.setCreatedAt(LocalDateTime.of(2026, 12, 20, 9, 0, 0));
		refreshed.setUpdatedAt(LocalDateTime.of(2026, 12, 21, 16, 40, 0));

		Mockito.when(routesMapper.selectOne(Mockito.any())).thenReturn(current, refreshed);
		Mockito.when(routesMapper.selectCount(Mockito.any())).thenReturn(0L);
		Mockito.when(routesMapper.update(Mockito.isNull(), Mockito.any())).thenReturn(1);

		WxExternalRoutesController controller =
				new WxExternalRoutesController(
						new WxExternalRoutesListService(routesMapper),
						new WxExternalRoutesCreateService(routesMapper, configMapper),
						new WxExternalRoutesUpdateService(routesMapper),
						new WxExternalRoutesDeleteService(routesMapper));
		MockMvc mockMvc =
				MockMvcBuilders.standaloneSetup(controller)
						.setControllerAdvice(new CompanysAdminV1ExceptionAdvice())
						.setCustomArgumentResolvers(new FlexibleBodyMethodArgumentResolver(new ObjectMapper(), null))
						.build();

		mockMvc.perform(
						put("/api/v1/wxexternalroutes/update/12")
								.contentType(MediaType.APPLICATION_JSON)
								.content("{\"route_name\":\"新首页\",\"route_info\":\"pages/new/index\"}")
								.requestAttr(OPERATOR_JWT_USER_DATA, Map.of("company_id", 127L)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.data.wx_external_routes_id").value("12"))
				.andExpect(jsonPath("$.data.company_id").value("127"))
				.andExpect(jsonPath("$.data.wx_external_config_id").value("5"))
				.andExpect(jsonPath("$.data.route_name").value("新首页"))
				.andExpect(jsonPath("$.data.route_info").value("pages/new/index"))
				.andExpect(jsonPath("$.data.route_desc").value("原描述"))
				.andExpect(jsonPath("$.data.created_at.timezone").value("PRC"))
				.andExpect(jsonPath("$.data.updated_at.timezone").value("PRC"));
	}
}
