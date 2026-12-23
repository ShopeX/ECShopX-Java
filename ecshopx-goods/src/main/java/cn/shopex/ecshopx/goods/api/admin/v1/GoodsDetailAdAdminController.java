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

package cn.shopex.ecshopx.goods.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.goods.service.detailad.GoodsDetailAdAdminService;
import cn.shopex.ecshopx.goods.service.detailad.GoodsDetailAdAdminService.RelGoodsInput;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-商品详情广告", description = "商品详情广告列表/详情/新增/编辑/发布下架/排序/删除（同一商品同一广告位允许多条）")
@RestController("goodsAdminV1GoodsDetailAd")
@RequestMapping("/api/v1/goods/detail-ads")
public class GoodsDetailAdAdminController {

	private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

	private final GoodsDetailAdAdminService adAdminService;

	public GoodsDetailAdAdminController(GoodsDetailAdAdminService adAdminService) {
		this.adAdminService = adAdminService;
	}

	@Operation(
			summary = "商品详情广告列表",
			description = "按 name 模糊、position(naverpay_top/buy_button_top)、status(0待发布/1已发布/2已下架)筛选；sort DESC、id DESC。")
	@Activated(routeAlias = "goods.detailads.list")
	@GetMapping(name = "商品详情广告列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> list(
			HttpServletRequest request,
			@RequestParam(value = "name", required = false) String name,
			@RequestParam(value = "title", required = false) String title,
			@RequestParam(value = "position", required = false) String position,
			@RequestParam(value = "status", required = false) Integer status,
			@RequestParam(value = "page", defaultValue = "1") int page,
			@RequestParam(value = "pageSize", required = false) Integer pageSize) {
		long companyId = readCompanyId(request);
		String keyword = StringUtils.hasText(name) ? name : title;
		return ResponseEntity.ok(
				ApiResult.ok(adAdminService.list(companyId, keyword, position, status, page, pageSize == null ? 10 : pageSize)));
	}

	@Operation(summary = "商品详情广告详情", description = "含 goods_list 回显（按 SPU 归并：all_spec + item_ids）。")
	@Activated(routeAlias = "goods.detailads.detail")
	@GetMapping(value = "/{id}", name = "商品详情广告详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> detail(
			HttpServletRequest request, @PathVariable("id") long id) {
		return ResponseEntity.ok(ApiResult.ok(adAdminService.detail(readCompanyId(request), id)));
	}

	@Operation(
			summary = "新增商品详情广告",
			description =
					"Body：name、position、image_url、link(字符串或链接对象)、start_time/end_time(秒，空=不限)、goods_scope(0全部/1指定)、sort、"
							+ "goods_scope=1 时 goods:[{goods_id,all_spec,item_ids}] 或 goods_ids:[SPU..](全规格)。新建恒为待发布，不做 SPU+广告位唯一校验。")
	@Activated(routeAlias = "goods.detailads.create")
	@PostMapping(name = "新增商品详情广告")
	public ResponseEntity<ApiResult<Map<String, Object>>> create(
			HttpServletRequest request, @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyId(request);
		Map<String, Object> input = mergeInput(request, body);
		return ResponseEntity.ok(
				ApiResult.ok(
						adAdminService.create(
								companyId,
								nameOf(input),
								asString(input.get("position")),
								imageOf(input),
								linkOf(input),
								parseOptionalLong(input.get("start_time"), "开始时间无效"),
								parseOptionalLong(input.get("end_time"), "结束时间无效"),
								parseOptionalInt(firstPresent(input, "goods_scope", "scope"), "商品范围参数无效"),
								parseOptionalInt(input.get("sort"), "排序参数无效"),
								parseRelGoods(input))));
	}

	@Operation(summary = "编辑商品详情广告", description = "字段同新增；关联商品全量覆盖。")
	@Activated(routeAlias = "goods.detailads.update")
	@PutMapping(value = "/{id}", name = "编辑商品详情广告")
	public ResponseEntity<ApiResult<Map<String, Object>>> update(
			HttpServletRequest request,
			@PathVariable("id") long id,
			@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyId(request);
		Map<String, Object> input = mergeInput(request, body);
		return ResponseEntity.ok(
				ApiResult.ok(
						adAdminService.update(
								companyId,
								id,
								nameOf(input),
								asString(input.get("position")),
								imageOf(input),
								linkOf(input),
								parseOptionalLong(input.get("start_time"), "开始时间无效"),
								parseOptionalLong(input.get("end_time"), "结束时间无效"),
								parseOptionalInt(firstPresent(input, "goods_scope", "scope"), "商品范围参数无效"),
								parseOptionalInt(input.get("sort"), "排序参数无效"),
								parseRelGoods(input))));
	}

	@Operation(summary = "发布或下架商品详情广告", description = "Body：status 仅 1(已发布) 或 2(已下架)。")
	@Activated(routeAlias = "goods.detailads.status")
	@PutMapping(value = "/{id}/status", name = "修改商品详情广告状态")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateStatus(
			HttpServletRequest request,
			@PathVariable("id") long id,
			@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyId(request);
		Map<String, Object> input = mergeInput(request, body);
		Integer status = parseOptionalInt(input.get("status"), "状态参数无效");
		return ResponseEntity.ok(ApiResult.ok(adAdminService.updateStatus(companyId, id, status)));
	}

	@Operation(summary = "修改商品详情广告排序", description = "Body：sort（越大越靠前），供列表行内编辑。")
	@Activated(routeAlias = "goods.detailads.sort")
	@PutMapping(value = "/{id}/sort", name = "修改商品详情广告排序")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateSort(
			HttpServletRequest request,
			@PathVariable("id") long id,
			@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyId(request);
		Map<String, Object> input = mergeInput(request, body);
		Integer sort = parseOptionalInt(input.get("sort"), "排序参数无效");
		return ResponseEntity.ok(ApiResult.ok(adAdminService.updateSort(companyId, id, sort)));
	}

	@Operation(summary = "删除商品详情广告")
	@Activated(routeAlias = "goods.detailads.delete")
	@DeleteMapping(value = "/{id}", name = "删除商品详情广告")
	public ResponseEntity<ApiResult<Map<String, Object>>> delete(
			HttpServletRequest request, @PathVariable("id") long id) {
		return ResponseEntity.ok(ApiResult.ok(adAdminService.delete(readCompanyId(request), id)));
	}

	// ---- parsing ----

	private static String nameOf(Map<String, Object> input) {
		Object name = firstPresent(input, "name", "title");
		return asString(name);
	}

	private static String imageOf(Map<String, Object> input) {
		return asString(firstPresent(input, "image_url", "image"));
	}

	private static String linkOf(Map<String, Object> input) {
		Object link = firstPresent(input, "link", "link_url");
		if (link == null) {
			return null;
		}
		if (link instanceof String s) {
			return s;
		}
		try {
			return OBJECT_MAPPER.writeValueAsString(link);
		} catch (JsonProcessingException e) {
			throw new BadRequestException("广告链接参数无效");
		}
	}

	static List<RelGoodsInput> parseRelGoods(Map<String, Object> input) {
		Object goodsRaw = firstPresent(input, "goods", "rel_goods");
		if (goodsRaw == null) {
			goodsRaw = firstPresent(input, "goods_list", "goods_ids");
		}
		if (goodsRaw == null) {
			return List.of();
		}
		List<RelGoodsInput> out = new ArrayList<>();
		if (goodsRaw instanceof Collection<?> col) {
			for (Object item : col) {
				out.add(toRelGoodsInput(item));
			}
			return out;
		}
		out.add(toRelGoodsInput(goodsRaw));
		return out;
	}

	private static RelGoodsInput toRelGoodsInput(Object item) {
		if (item instanceof Number n) {
			return new RelGoodsInput(n.longValue(), List.of(), true);
		}
		if (item instanceof Map<?, ?> map) {
			Object goodsIdRaw = firstPresent(map, "goods_id", "goodsId");
			if (goodsIdRaw == null && map.get("id") != null) {
				goodsIdRaw = map.get("id");
			}
			Long goodsId = parseRequiredLong(goodsIdRaw, "关联商品ID无效");
			boolean allSpec = parseAllSpec(map);
			List<Long> itemIds = new ArrayList<>();
			Object itemIdsRaw = firstPresent(map, "item_ids", "itemIds");
			if (itemIdsRaw != null) {
				itemIds.addAll(parseLongList(itemIdsRaw));
			}
			Object itemIdRaw = firstPresent(map, "item_id", "itemId");
			if (itemIdRaw != null) {
				Long single = parseOptionalLong(itemIdRaw, "关联规格ID无效");
				if (single != null && single > 0) {
					itemIds.add(single);
				} else if (single != null && single == 0L) {
					allSpec = true;
				}
			}
			return new RelGoodsInput(goodsId, itemIds, allSpec);
		}
		Long goodsId = parseRequiredLong(item, "关联商品ID无效");
		return new RelGoodsInput(goodsId, List.of(), true);
	}

	private static boolean parseAllSpec(Map<?, ?> map) {
		Object raw = firstPresent(map, "all_spec", "allSpec");
		if (raw == null) {
			raw = firstPresent(map, "is_all_spec", "isAllSpec");
		}
		if (raw instanceof Boolean b) {
			return b;
		}
		if (raw != null) {
			String s = String.valueOf(raw).trim();
			if ("true".equalsIgnoreCase(s) || "1".equals(s)) {
				return true;
			}
			if ("false".equalsIgnoreCase(s) || "0".equals(s)) {
				return false;
			}
		}
		// 无 all_spec 且无 item_ids 时按全规格处理
		return firstPresent(map, "item_ids", "itemIds") == null && firstPresent(map, "item_id", "itemId") == null;
	}

	private static List<Long> parseLongList(Object raw) {
		List<Long> out = new ArrayList<>();
		if (raw instanceof Collection<?> col) {
			for (Object item : col) {
				Long v = parseOptionalLong(item, "关联规格ID无效");
				if (v != null) {
					out.add(v);
				}
			}
			return out;
		}
		if (raw instanceof Object[] arr) {
			for (Object item : arr) {
				Long v = parseOptionalLong(item, "关联规格ID无效");
				if (v != null) {
					out.add(v);
				}
			}
			return out;
		}
		Long single = parseOptionalLong(raw, "关联规格ID无效");
		if (single != null) {
			out.add(single);
		}
		return out;
	}

	private static long readCompanyId(HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object v = ud.get("company_id");
		if (v instanceof Number n && n.longValue() > 0) {
			return n.longValue();
		}
		throw new UnauthorizedException("未登录");
	}

	private static Map<String, Object> mergeInput(HttpServletRequest request, Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		if (request != null) {
			Map<String, String[]> params = request.getParameterMap();
			if (params != null) {
				for (Map.Entry<String, String[]> entry : params.entrySet()) {
					String[] values = entry.getValue();
					if (values == null || values.length == 0) {
						continue;
					}
					merged.put(entry.getKey(), values.length == 1 ? values[0] : List.of(values));
				}
			}
		}
		if (body != null) {
			merged.putAll(body);
		}
		return merged;
	}

	private static Object firstPresent(Map<?, ?> map, String... keys) {
		for (String key : keys) {
			if (map.containsKey(key) && map.get(key) != null) {
				return map.get(key);
			}
		}
		return null;
	}

	private static String asString(Object value) {
		return value == null ? null : String.valueOf(value);
	}

	private static Long parseRequiredLong(Object raw, String errorMessage) {
		Long parsed = parseOptionalLong(raw, errorMessage);
		if (parsed == null) {
			throw new BadRequestException(errorMessage);
		}
		return parsed;
	}

	private static Long parseOptionalLong(Object raw, String errorMessage) {
		if (raw == null) {
			return null;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		if (raw instanceof Map<?, ?> map) {
			Object nested = firstPresent(map, "goods_id", "item_id");
			return nested == null ? null : parseOptionalLong(nested, errorMessage);
		}
		String s = String.valueOf(raw).trim();
		if (!StringUtils.hasText(s)) {
			return null;
		}
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException ex) {
			throw new BadRequestException(errorMessage);
		}
	}

	private static Integer parseOptionalInt(Object raw, String errorMessage) {
		if (raw == null) {
			return null;
		}
		if (raw instanceof Number n) {
			return n.intValue();
		}
		String s = String.valueOf(raw).trim();
		if (!StringUtils.hasText(s)) {
			return null;
		}
		try {
			return Integer.parseInt(s);
		} catch (NumberFormatException ex) {
			throw new BadRequestException(errorMessage);
		}
	}
}
