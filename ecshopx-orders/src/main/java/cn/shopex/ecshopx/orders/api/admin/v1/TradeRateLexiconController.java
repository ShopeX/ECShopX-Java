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

package cn.shopex.ecshopx.orders.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.espier.api.admin.v1.EspierAdminJwtControllerSupport;
import cn.shopex.ecshopx.orders.service.admin.TradeRateLexiconAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-评价词库", description = "评价标签词/禁用词/敏感词维护")
@RestController("ordersAdminV1TradeRateLexicon")
@RequestMapping("/api/v1/trade")
public class TradeRateLexiconController {

	private final TradeRateLexiconAdminService tradeRateLexiconAdminService;

	public TradeRateLexiconController(TradeRateLexiconAdminService tradeRateLexiconAdminService) {
		this.tradeRateLexiconAdminService = tradeRateLexiconAdminService;
	}

	@Operation(summary = "评价词库列表", operationId = "traderate.lexicon.list.get")
	@Activated(routeAlias = "traderate.lexicon.list.get")
	@GetMapping(value = "/rate/lexicon", name = "评价词库列表")
	public ApiResult<Map<String, Object>> list(@Parameter(hidden = true) HttpServletRequest request) {
		String wordName = EspierAdminJwtControllerSupport.optionalTrimmedString(request.getParameter("word_name"));
		String wordType = EspierAdminJwtControllerSupport.optionalTrimmedString(request.getParameter("word_type"));
		int page = parsePositive(request.getParameter("page"), 1);
		int pageSize = parsePositive(request.getParameter("pageSize"), 20);
		return ApiResult.ok(
				tradeRateLexiconAdminService.list(
						readCompanyIdFromJwt(request), wordName, wordType, page, pageSize));
	}

	@Operation(summary = "评价词库详情", operationId = "traderate.lexicon.detail.get")
	@Activated(routeAlias = "traderate.lexicon.detail.get")
	@GetMapping(value = "/rate/lexicon/{lexicon_id}", name = "评价词库详情")
	public ApiResult<Map<String, Object>> detail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("lexicon_id") String lexiconId) {
		return ApiResult.ok(
				tradeRateLexiconAdminService.detail(readCompanyIdFromJwt(request), parseLexiconId(lexiconId)));
	}

	@Operation(summary = "新增评价词条", operationId = "traderate.lexicon.create.post")
	@Activated(routeAlias = "traderate.lexicon.create.post")
	@PostMapping(
			value = "/rate/lexicon",
			name = "新增评价词条",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> create(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		return ApiResult.ok(tradeRateLexiconAdminService.create(readCompanyIdFromJwt(request), merge(request, body)));
	}

	@Operation(summary = "编辑评价词条", operationId = "traderate.lexicon.update.put")
	@Activated(routeAlias = "traderate.lexicon.update.put")
	@PutMapping(
			value = "/rate/lexicon/{lexicon_id}",
			name = "编辑评价词条",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> update(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("lexicon_id") String lexiconId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		return ApiResult.ok(
				tradeRateLexiconAdminService.update(
						readCompanyIdFromJwt(request), parseLexiconId(lexiconId), merge(request, body)));
	}

	@Operation(summary = "删除评价词条", operationId = "traderate.lexicon.delete")
	@Activated(routeAlias = "traderate.lexicon.delete")
	@DeleteMapping(value = "/rate/lexicon/{lexicon_id}", name = "删除评价词条")
	public ApiResult<Map<String, Object>> delete(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("lexicon_id") String lexiconId) {
		tradeRateLexiconAdminService.delete(readCompanyIdFromJwt(request), parseLexiconId(lexiconId));
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", 1);
		return ApiResult.ok(data);
	}

	private static Map<String, Object> merge(HttpServletRequest request, Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		return merged;
	}

	private static long parseLexiconId(String raw) {
		String trimmed = EspierAdminJwtControllerSupport.optionalTrimmedString(raw);
		if (trimmed == null) {
			throw new BadRequestException("词条不存在");
		}
		try {
			long id = Long.parseLong(trimmed);
			if (id < 1L) {
				throw new BadRequestException("词条不存在");
			}
			return id;
		} catch (NumberFormatException e) {
			throw new BadRequestException("词条不存在");
		}
	}

	private static int parsePositive(String raw, int defaultValue) {
		if (raw == null || raw.isBlank()) {
			return defaultValue;
		}
		try {
			int v = Integer.parseInt(raw.trim());
			return v < 1 ? defaultValue : v;
		} catch (NumberFormatException e) {
			return defaultValue;
		}
	}

	private static long readCompanyIdFromJwt(HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> jwt)) {
			throw new UnauthorizedException("未登录");
		}
		Object companyIdObj = jwt.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		try {
			return Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}
}
