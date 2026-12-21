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

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.companys.domain.WxExternalRoutes;
import cn.shopex.ecshopx.companys.mapper.WxExternalRoutesMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class WxExternalRoutesListService {

	private final WxExternalRoutesMapper wxExternalRoutesMapper;

	public WxExternalRoutesListService(WxExternalRoutesMapper wxExternalRoutesMapper) {
		this.wxExternalRoutesMapper = wxExternalRoutesMapper;
	}

	public Map<String, Object> getWxExternalRoutesList(
			long companyId, String wxExternalConfigIdRaw, String routeNameRaw, int page, int pageSize) {
		long configId = parseRequiredConfigId(wxExternalConfigIdRaw);
		int p = page < 1 ? 1 : page;
		int ps = pageSize < 1 ? 20 : pageSize;

		LambdaQueryWrapper<WxExternalRoutes> w = new LambdaQueryWrapper<>();
		w.eq(WxExternalRoutes::getCompanyId, companyId);
		w.eq(WxExternalRoutes::getWxExternalConfigId, configId);

		String routeName = routeNameRaw == null ? "" : routeNameRaw.trim();
		if (!routeName.isEmpty()) {
			w.eq(WxExternalRoutes::getRouteName, routeName);
		}

		w.orderByDesc(WxExternalRoutes::getCreatedAt);

		Long totalLong = wxExternalRoutesMapper.selectCount(w);
		long totalCount = totalLong == null ? 0L : totalLong;
		if (totalCount == 0L) {
			return Map.of("total_count", 0L, "list", List.of());
		}

		Page<WxExternalRoutes> mpPage = new Page<>(p, ps, false);
		wxExternalRoutesMapper.selectPage(mpPage, w);

		List<Map<String, Object>> listMaps = new ArrayList<>();
		for (WxExternalRoutes e : mpPage.getRecords()) {
			LinkedHashMap<String, Object> row = new LinkedHashMap<>();
			Long rowId = e.getWxExternalRoutesId();
			Long cfgId = e.getWxExternalConfigId();
			Long cmpId = e.getCompanyId();
			row.put("wx_external_routes_id", rowId == null ? null : String.valueOf(rowId));
			row.put("company_id", cmpId == null ? null : String.valueOf(cmpId));
			row.put("wx_external_config_id", cfgId == null ? null : String.valueOf(cfgId));
			row.put("route_name", e.getRouteName());
			row.put("route_info", e.getRouteInfo());
			row.put("route_desc", e.getRouteDesc());
			row.put("created_at", formatDateTimeString(e.getCreatedAt()));
			row.put("updated_at", formatDateTimeString(e.getUpdatedAt()));
			listMaps.add(row);
		}

		Map<String, Object> data = new LinkedHashMap<>();
		data.put("total_count", totalCount);
		data.put("list", listMaps);
		return data;
	}

	private static long parseRequiredConfigId(String raw) {
		String s = raw == null ? "" : raw.trim();
		if (s.isEmpty()) {
			throw new ResourceException("配置ID必填");
		}
		long id;
		try {
			id = Long.parseLong(s);
		} catch (NumberFormatException e) {
			throw new ResourceException("配置ID必填");
		}
		if (id <= 0L) {
			throw new ResourceException("配置ID必填");
		}
		return id;
	}

	private static String formatDateTimeString(LocalDateTime t) {
		if (t == null) {
			return null;
		}
		return String.format(
				Locale.ROOT,
				"%04d-%02d-%02d %02d:%02d:%02d",
				t.getYear(),
				t.getMonthValue(),
				t.getDayOfMonth(),
				t.getHour(),
				t.getMinute(),
				t.getSecond());
	}
}
