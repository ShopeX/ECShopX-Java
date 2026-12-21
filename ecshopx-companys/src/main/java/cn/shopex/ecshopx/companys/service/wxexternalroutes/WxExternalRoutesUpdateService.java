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
import cn.shopex.ecshopx.companys.domain.WxExternalRoutes;
import cn.shopex.ecshopx.companys.mapper.WxExternalRoutesMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class WxExternalRoutesUpdateService {

	private final WxExternalRoutesMapper wxExternalRoutesMapper;

	public WxExternalRoutesUpdateService(WxExternalRoutesMapper wxExternalRoutesMapper) {
		this.wxExternalRoutesMapper = wxExternalRoutesMapper;
	}

	public Map<String, Object> updateWxExternalRoutes(
			long companyId, String pathIdRaw, Map<String, Object> body) {
		if (body == null) {
			body = Map.of();
		}

		String routesIdStr = resolveRoutesIdRaw(pathIdRaw, body);
		if (routesIdStr.isEmpty()) {
			throw new BadRequestException("请填写路径ID");
		}

		Object routeNameObj = body.get("route_name");
		if (routeNameObj == null || String.valueOf(routeNameObj).trim().isEmpty()) {
			throw new BadRequestException("请填写页面名称");
		}
		String routeName = String.valueOf(routeNameObj).trim();

		Object routeInfoObj = body.get("route_info");
		if (routeInfoObj == null || String.valueOf(routeInfoObj).trim().isEmpty()) {
			throw new BadRequestException("请填写小程序路径");
		}
		String routeInfo = String.valueOf(routeInfoObj).trim();

		long routesId;
		try {
			routesId = Long.parseLong(routesIdStr);
		} catch (NumberFormatException e) {
			throw new ResourceException("未查询到更新数据");
		}
		if (routesId <= 0L) {
			throw new ResourceException("未查询到更新数据");
		}

		LambdaQueryWrapper<WxExternalRoutes> rowWrapper =
				new LambdaQueryWrapper<WxExternalRoutes>()
						.eq(WxExternalRoutes::getCompanyId, companyId)
						.eq(WxExternalRoutes::getWxExternalRoutesId, routesId);
		WxExternalRoutes current = wxExternalRoutesMapper.selectOne(rowWrapper);
		if (current == null) {
			throw new ResourceException("未查询到更新数据");
		}

		long configIdToCheck = resolveConfigIdForDupCheck(body, current.getWxExternalConfigId());
		Long dupCount =
				wxExternalRoutesMapper.selectCount(
						new LambdaQueryWrapper<WxExternalRoutes>()
								.eq(WxExternalRoutes::getWxExternalConfigId, configIdToCheck)
								.eq(WxExternalRoutes::getRouteInfo, routeInfo)
								.ne(WxExternalRoutes::getWxExternalRoutesId, routesId));
		if (dupCount != null && dupCount > 0L) {
			throw new ResourceException("路径已存在");
		}

		boolean updateRouteDesc = body.containsKey("route_desc") && body.get("route_desc") != null;
		String newRouteDesc = updateRouteDesc ? stringValue(body.get("route_desc")) : null;

		LocalDateTime now = LocalDateTime.now();
		LambdaUpdateWrapper<WxExternalRoutes> uw =
				new LambdaUpdateWrapper<WxExternalRoutes>()
						.eq(WxExternalRoutes::getCompanyId, companyId)
						.eq(WxExternalRoutes::getWxExternalRoutesId, routesId)
						.set(WxExternalRoutes::getRouteName, routeName)
						.set(WxExternalRoutes::getRouteInfo, routeInfo)
						.set(WxExternalRoutes::getUpdatedAt, now);
		if (updateRouteDesc) {
			uw.set(WxExternalRoutes::getRouteDesc, newRouteDesc);
		}

		int updated = wxExternalRoutesMapper.update(null, uw);
		if (updated == 0) {
			throw new ResourceException("未查询到更新数据");
		}

		WxExternalRoutes refreshed = wxExternalRoutesMapper.selectOne(rowWrapper);
		if (refreshed == null) {
			throw new ResourceException("未查询到更新数据");
		}

		Map<String, Object> data = new LinkedHashMap<>();
		Long rowId = refreshed.getWxExternalRoutesId();
		data.put("wx_external_routes_id", rowId != null ? String.valueOf(rowId) : null);
		data.put("company_id", String.valueOf(refreshed.getCompanyId()));
		data.put("wx_external_config_id", String.valueOf(refreshed.getWxExternalConfigId()));
		data.put("route_name", refreshed.getRouteName());
		data.put("route_info", refreshed.getRouteInfo());
		data.put("route_desc", refreshed.getRouteDesc());
		data.put("created_at", carbonStyleDateTime(refreshed.getCreatedAt()));
		data.put("updated_at", carbonStyleDateTime(refreshed.getUpdatedAt()));
		return data;
	}

	private static String resolveRoutesIdRaw(String pathIdRaw, Map<String, Object> body) {
		Object bodyId = body.get("wx_external_routes_id");
		if (bodyId != null) {
			String s = String.valueOf(bodyId).trim();
			if (!s.isEmpty()) {
				return s;
			}
		}
		return pathIdRaw == null ? "" : pathIdRaw.trim();
	}

	private static long resolveConfigIdForDupCheck(Map<String, Object> body, Long fallbackConfigId) {
		Object cfgObj = body.get("wx_external_config_id");
		if (cfgObj != null) {
			String s = String.valueOf(cfgObj).trim();
			if (!s.isEmpty()) {
				try {
					long parsed = Long.parseLong(s);
					if (parsed > 0L) {
						return parsed;
					}
				} catch (NumberFormatException ignored) {
					// 回退到当前行所属配置 ID
				}
			}
		}
		return fallbackConfigId == null ? 0L : fallbackConfigId;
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
