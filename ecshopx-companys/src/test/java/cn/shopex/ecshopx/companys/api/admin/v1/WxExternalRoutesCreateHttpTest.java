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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

class WxExternalRoutesCreateHttpTest {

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
	@DisplayName("POST /api/v1/wxexternalroutes/create：必填参数缺失、配置不存在、路径重复均返回 422")
	void createValidatesRequiredConfigAndDuplicate() throws Exception {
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
						post("/api/v1/wxexternalroutes/create")
								.contentType(MediaType.APPLICATION_JSON)
								.content("{\"route_name\":\"首页\",\"route_info\":\"pages/index/index\"}")
								.requestAttr(OPERATOR_JWT_USER_DATA, Map.of("company_id", 127L)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.status_code").value(422))
				.andExpect(jsonPath("$.data.message").value("请填写配置ID"));

		mockMvc.perform(
						post("/api/v1/wxexternalroutes/create")
								.contentType(MediaType.APPLICATION_JSON)
								.content("{\"wx_external_config_id\":5,\"route_info\":\"pages/index/index\"}")
								.requestAttr(OPERATOR_JWT_USER_DATA, Map.of("company_id", 127L)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.status_code").value(422))
				.andExpect(jsonPath("$.data.message").value("请填写页面名称"));

		mockMvc.perform(
						post("/api/v1/wxexternalroutes/create")
								.contentType(MediaType.APPLICATION_JSON)
								.content("{\"wx_external_config_id\":5,\"route_name\":\"首页\"}")
								.requestAttr(OPERATOR_JWT_USER_DATA, Map.of("company_id", 127L)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.status_code").value(422))
				.andExpect(jsonPath("$.data.message").value("请填写页面路径"));

		Mockito.when(configMapper.selectOne(Mockito.any())).thenReturn(null);
		mockMvc.perform(
						post("/api/v1/wxexternalroutes/create")
								.contentType(MediaType.APPLICATION_JSON)
								.content("{\"wx_external_config_id\":5,\"route_name\":\"首页\",\"route_info\":\"pages/index/index\"}")
								.requestAttr(OPERATOR_JWT_USER_DATA, Map.of("company_id", 127L)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.status_code").value(422))
				.andExpect(jsonPath("$.data.message").value("外部小程序配置不存在"));

		WxExternalConfig cfg = new WxExternalConfig();
		cfg.setWxExternalConfigId(5L);
		cfg.setCompanyId(127L);
		Mockito.when(configMapper.selectOne(Mockito.any())).thenReturn(cfg);
		Mockito.when(routesMapper.selectCount(Mockito.any())).thenReturn(1L);

		mockMvc.perform(
						post("/api/v1/wxexternalroutes/create")
								.contentType(MediaType.APPLICATION_JSON)
								.content("{\"wx_external_config_id\":5,\"route_name\":\"首页\",\"route_info\":\"pages/index/index\"}")
								.requestAttr(OPERATOR_JWT_USER_DATA, Map.of("company_id", 127L)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.status_code").value(422))
				.andExpect(jsonPath("$.data.message").value("路径已存在"));
	}

	@Test
	@DisplayName("POST /api/v1/wxexternalroutes/create：创建成功返回 8 键回显（Carbon 时间对象，route_desc 缺省空串）")
	void createSucceedsAndReturns8KeyCarbonPayload() throws Exception {
		WxExternalRoutesMapper routesMapper = Mockito.mock(WxExternalRoutesMapper.class);
		WxExternalConfigMapper configMapper = Mockito.mock(WxExternalConfigMapper.class);

		WxExternalConfig cfg = new WxExternalConfig();
		cfg.setWxExternalConfigId(5L);
		cfg.setCompanyId(127L);
		Mockito.when(configMapper.selectOne(Mockito.any())).thenReturn(cfg);
		Mockito.when(routesMapper.selectCount(Mockito.any())).thenReturn(0L);
		Mockito.doAnswer(
						inv -> {
							WxExternalRoutes entity = inv.getArgument(0);
							entity.setWxExternalRoutesId(99L);
							return 1;
						})
				.when(routesMapper)
				.insert(Mockito.any(WxExternalRoutes.class));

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
						post("/api/v1/wxexternalroutes/create")
								.contentType(MediaType.APPLICATION_JSON)
								.content("{\"wx_external_config_id\":5,\"route_name\":\"首页\",\"route_info\":\"pages/index/index\"}")
								.requestAttr(OPERATOR_JWT_USER_DATA, Map.of("company_id", 127L)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.data.wx_external_routes_id").value("99"))
				.andExpect(jsonPath("$.data.company_id").value("127"))
				.andExpect(jsonPath("$.data.wx_external_config_id").value("5"))
				.andExpect(jsonPath("$.data.route_name").value("首页"))
				.andExpect(jsonPath("$.data.route_info").value("pages/index/index"))
				.andExpect(jsonPath("$.data.route_desc").value(""))
				.andExpect(jsonPath("$.data.created_at.timezone").value("PRC"))
				.andExpect(jsonPath("$.data.updated_at.timezone_type").value(3));
	}
}
