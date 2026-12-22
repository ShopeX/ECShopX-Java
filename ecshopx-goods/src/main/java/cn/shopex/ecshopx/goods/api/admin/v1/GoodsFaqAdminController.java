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
import cn.shopex.ecshopx.goods.service.faq.GoodsFaqAdminService;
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
@Tag(name = "管理端-商品FAQ", description = "商品FAQ列表/详情/关联商品/新增/编辑/发布下架/删除")
@RestController("goodsAdminV1GoodsFaq")
@RequestMapping("/api/v1/goods/faqs")
public class GoodsFaqAdminController {

	private final GoodsFaqAdminService faqAdminService;

	public GoodsFaqAdminController(GoodsFaqAdminService faqAdminService) {
		this.faqAdminService = faqAdminService;
	}

	@Operation(summary = "商品FAQ列表")
	@Activated(routeAlias = "goods.faqs.list")
	@GetMapping(name = "商品FAQ列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> list(
			HttpServletRequest request,
			@RequestParam(value = "question", required = false) String question,
			@RequestParam(value = "answer", required = false) String answer,
			@RequestParam(value = "goods_id", required = false) Long goodsId,
			@RequestParam(value = "faq_ids", required = false) String faqIdsRaw,
			@RequestParam(value = "status", required = false) Integer status,
			@RequestParam(value = "page", defaultValue = "1") int page,
			@RequestParam(value = "pageSize", required = false) Integer pageSize) {
		long companyId = readCompanyId(request);
		int resolvedPageSize = pageSize != null ? pageSize : 10;
		List<Long> faqIds = parseFaqIds(faqIdsRaw);
		return ResponseEntity.ok(
				ApiResult.ok(
						faqAdminService.list(
								companyId, question, answer, goodsId, faqIds, status, page, resolvedPageSize)));
	}

	@Operation(summary = "商品FAQ详情")
	@Activated(routeAlias = "goods.faqs.detail")
	@GetMapping(value = "/{id}", name = "商品FAQ详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> detail(
			HttpServletRequest request, @PathVariable("id") long id) {
		long companyId = readCompanyId(request);
		return ResponseEntity.ok(ApiResult.ok(faqAdminService.detail(companyId, id)));
	}

	@Operation(summary = "查看FAQ关联商品")
	@Activated(routeAlias = "goods.faqs.goods.list")
	@GetMapping(value = "/{id}/goods", name = "商品FAQ关联商品列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> listGoods(
			HttpServletRequest request,
			@PathVariable("id") long id,
			@RequestParam(value = "page", defaultValue = "1") int page,
			@RequestParam(value = "pageSize", required = false) Integer pageSize) {
		long companyId = readCompanyId(request);
		int resolvedPageSize = pageSize != null ? pageSize : 20;
		return ResponseEntity.ok(
				ApiResult.ok(faqAdminService.listGoods(companyId, id, page, resolvedPageSize)));
	}

	@Operation(summary = "新增商品FAQ")
	@Activated(routeAlias = "goods.faqs.create")
	@PostMapping(name = "新增商品FAQ")
	public ResponseEntity<ApiResult<Map<String, Object>>> create(
			HttpServletRequest request, @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyId(request);
		Map<String, Object> input = mergeInput(request, body);
		String question = asString(input.get("question"));
		String answer = asString(input.get("answer"));
		List<Long> goodsIds = parseGoodsIds(input.get("goods_ids"));
		return ResponseEntity.ok(
				ApiResult.ok(faqAdminService.create(companyId, question, answer, goodsIds)));
	}

	@Operation(summary = "编辑商品FAQ")
	@Activated(routeAlias = "goods.faqs.update")
	@PutMapping(value = "/{id}", name = "编辑商品FAQ")
	public ResponseEntity<ApiResult<Map<String, Object>>> update(
			HttpServletRequest request,
			@PathVariable("id") long id,
			@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyId(request);
		Map<String, Object> input = mergeInput(request, body);
		String question = asString(input.get("question"));
		String answer = asString(input.get("answer"));
		List<Long> goodsIds = parseGoodsIds(input.get("goods_ids"));
		return ResponseEntity.ok(
				ApiResult.ok(faqAdminService.update(companyId, id, question, answer, goodsIds)));
	}

	@Operation(summary = "发布或下架商品FAQ")
	@Activated(routeAlias = "goods.faqs.status")
	@PutMapping(value = "/{id}/status", name = "修改商品FAQ状态")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateStatus(
			HttpServletRequest request,
			@PathVariable("id") long id,
			@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyId(request);
		Map<String, Object> input = mergeInput(request, body);
		Integer status = parseOptionalInt(input.get("status"), "状态参数无效");
		return ResponseEntity.ok(ApiResult.ok(faqAdminService.updateStatus(companyId, id, status)));
	}

	@Operation(summary = "删除商品FAQ")
	@Activated(routeAlias = "goods.faqs.delete")
	@DeleteMapping(value = "/{id}", name = "删除商品FAQ")
	public ResponseEntity<ApiResult<Map<String, Object>>> delete(
			HttpServletRequest request, @PathVariable("id") long id) {
		long companyId = readCompanyId(request);
		return ResponseEntity.ok(ApiResult.ok(faqAdminService.delete(companyId, id)));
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

	private static Map<String, Object> mergeInput(
			HttpServletRequest request, Map<String, Object> body) {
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

	private static String asString(Object value) {
		return value == null ? null : String.valueOf(value);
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

	private static List<Long> parseFaqIds(String raw) {
		if (!StringUtils.hasText(raw)) {
			return List.of();
		}
		List<Long> out = new ArrayList<>();
		for (String part : raw.split(",")) {
			String trimmed = part.trim();
			if (!StringUtils.hasText(trimmed)) {
				continue;
			}
			try {
				out.add(Long.parseLong(trimmed));
			} catch (NumberFormatException ex) {
				throw new BadRequestException("faq_ids 参数无效");
			}
		}
		return out;
	}

	private static List<Long> parseGoodsIds(Object raw) {
		if (raw == null) {
			return List.of();
		}
		List<Long> out = new ArrayList<>();
		if (raw instanceof Collection<?> col) {
			for (Object item : col) {
				appendGoodsId(out, item);
			}
			return out;
		}
		if (raw instanceof Object[] arr) {
			for (Object item : arr) {
				appendGoodsId(out, item);
			}
			return out;
		}
		if (raw instanceof Number n) {
			out.add(n.longValue());
			return out;
		}
		String s = String.valueOf(raw).trim();
		if (!StringUtils.hasText(s)) {
			return List.of();
		}
		for (String part : s.split(",")) {
			String trimmed = part.trim();
			if (!StringUtils.hasText(trimmed)) {
				continue;
			}
			appendGoodsId(out, trimmed);
		}
		return out;
	}

	private static void appendGoodsId(List<Long> target, Object item) {
		if (item == null) {
			throw new BadRequestException("关联商品ID无效");
		}
		if (item instanceof Number n) {
			target.add(n.longValue());
			return;
		}
		if (item instanceof Map<?, ?> map && map.get("goods_id") != null) {
			appendGoodsId(target, map.get("goods_id"));
			return;
		}
		String s = String.valueOf(item).trim();
		try {
			target.add(Long.parseLong(s));
		} catch (NumberFormatException ex) {
			throw new BadRequestException("关联商品ID无效");
		}
	}
}
