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

package cn.shopex.ecshopx.companys.service.wxexternalroutes;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.companys.domain.WxExternalConfig;
import cn.shopex.ecshopx.companys.domain.WxExternalRoutes;
import cn.shopex.ecshopx.companys.mapper.WxExternalConfigMapper;
import cn.shopex.ecshopx.companys.mapper.WxExternalRoutesMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class WxExternalRoutesCreateService {

	private final WxExternalRoutesMapper wxExternalRoutesMapper;
	private final WxExternalConfigMapper wxExternalConfigMapper;

	public WxExternalRoutesCreateService(
			WxExternalRoutesMapper wxExternalRoutesMapper,
			WxExternalConfigMapper wxExternalConfigMapper) {
		this.wxExternalRoutesMapper = wxExternalRoutesMapper;
		this.wxExternalConfigMapper = wxExternalConfigMapper;
	}

	public Map<String, Object> create(Map<String, Object> body, long companyId) {
		if (body == null) {
			body = Map.of();
		}

		Object configIdRawObj = body.get("wx_external_config_id");
		if (configIdRawObj == null || String.valueOf(configIdRawObj).trim().isEmpty()) {
			throw new BadRequestException("请填写配置ID");
		}
		String configIdStr = String.valueOf(configIdRawObj).trim();

		Object routeNameObj = body.get("route_name");
		if (routeNameObj == null || String.valueOf(routeNameObj).trim().isEmpty()) {
			throw new BadRequestException("请填写页面名称");
		}
		String routeName = String.valueOf(routeNameObj).trim();

		Object routeInfoObj = body.get("route_info");
		if (routeInfoObj == null || String.valueOf(routeInfoObj).trim().isEmpty()) {
			throw new BadRequestException("请填写页面路径");
		}
		String routeInfo = String.valueOf(routeInfoObj).trim();

		if ("0".equals(configIdStr)) {
			throw new ResourceException("外部小程序配置ID错误");
		}
		long configId;
		try {
			configId = Long.parseLong(configIdStr);
		} catch (NumberFormatException e) {
			throw new ResourceException("外部小程序配置不存在");
		}
		if (configId <= 0L) {
			throw new ResourceException("外部小程序配置不存在");
		}

		WxExternalConfig config =
				wxExternalConfigMapper.selectOne(
						new LambdaQueryWrapper<WxExternalConfig>()
								.eq(WxExternalConfig::getCompanyId, companyId)
								.eq(WxExternalConfig::getWxExternalConfigId, configId));
		if (config == null) {
			throw new ResourceException("外部小程序配置不存在");
		}

		Long dupCount =
				wxExternalRoutesMapper.selectCount(
						new LambdaQueryWrapper<WxExternalRoutes>()
								.eq(WxExternalRoutes::getWxExternalConfigId, configId)
								.eq(WxExternalRoutes::getRouteInfo, routeInfo));
		if (dupCount != null && dupCount > 0L) {
			throw new ResourceException("路径已存在");
		}

		String routeDesc;
		if (!body.containsKey("route_desc") || body.get("route_desc") == null) {
			routeDesc = "";
		} else {
			routeDesc = stringValue(body.get("route_desc"));
		}

		LocalDateTime now = LocalDateTime.now();
		WxExternalRoutes entity = new WxExternalRoutes();
		entity.setCompanyId(companyId);
		entity.setWxExternalConfigId(configId);
		entity.setRouteName(routeName);
		entity.setRouteInfo(routeInfo);
		entity.setRouteDesc(routeDesc);
		entity.setCreatedAt(now);
		entity.setUpdatedAt(now);

		wxExternalRoutesMapper.insert(entity);

		Map<String, Object> data = new LinkedHashMap<>();
		Long rowId = entity.getWxExternalRoutesId();
		data.put("wx_external_routes_id", rowId != null ? String.valueOf(rowId) : null);
		data.put("company_id", String.valueOf(entity.getCompanyId()));
		data.put("wx_external_config_id", String.valueOf(entity.getWxExternalConfigId()));
		data.put("route_name", entity.getRouteName());
		data.put("route_info", entity.getRouteInfo());
		data.put("route_desc", entity.getRouteDesc());
		data.put("created_at", carbonStyleDateTime(entity.getCreatedAt()));
		data.put("updated_at", carbonStyleDateTime(entity.getUpdatedAt()));
		return data;
	}

	private static Map<String, Object> carbonStyleDateTime(LocalDateTime t) {
		if (t == null) {
			return null;
		}
		int micros = t.getNano() / 1000;
		String dateStr =
				String.format(
						Locale.ROOT,
						"%04d-%02d-%02d %02d:%02d:%02d.%06d",
						t.getYear(),
						t.getMonthValue(),
						t.getDayOfMonth(),
						t.getHour(),
						t.getMinute(),
						t.getSecond(),
						micros);
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("date", dateStr);
		m.put("timezone_type", 3);
		m.put("timezone", "PRC");
		return m;
	}

	private static String stringValue(Object o) {
		if (o == null) {
			return "";
		}
		if (o instanceof String s) {
			return s;
		}
		return String.valueOf(o);
	}
}
