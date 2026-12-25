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

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.goods.service.pcdecoration.GoodsPcDecorationAdminService;
import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-商品PC装修", description = "商品 PC 端组件式装修配置原样存取（仅传 config，与详情 intro 及模板装修一致）")
@RestController("goodsAdminV1GoodsPcDecoration")
@RequestMapping("/api/v1/goods/items")
public class GoodsPcDecorationAdminController {

	private final GoodsPcDecorationAdminService adminService;

	public GoodsPcDecorationAdminController(GoodsPcDecorationAdminService adminService) {
		this.adminService = adminService;
	}

	@Operation(summary = "获取商品PC端装修配置（原样返回前端保存的 config 字符串）")
	@GetMapping(value = "/{goods_id}/pc-decoration", name = "获取商品PC端装修配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDecoration(
			HttpServletRequest request,
			@PathVariable("goods_id") long goodsId,
			@RequestParam(value = "distributor_id", required = false) Long distributorIdParam) {
		Map<?, ?> jwt = requireOperatorJwt(request);
		long companyId = resolveCompanyId(jwt);
		long distributorId = resolveDistributorId(jwt, distributorIdParam);
		return ResponseEntity.ok(
				ApiResult.ok(adminService.getDecoration(companyId, goodsId, distributorId)));
	}

	@Operation(
			summary = "保存商品PC端装修配置（仅传 config，JSON 内容由前端控制，后端原样透传保存）",
			description = "请求体仅传 {\"config\": ...}（支持 JSON 字符串或 JSON 数组/对象，清空传 \"\" 或 \"[]\"）。")
	@RequestMapping(
			value = "/{goods_id}/pc-decoration",
			method = {RequestMethod.PUT, RequestMethod.POST},
			name = "保存商品PC端装修配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveDecoration(
			HttpServletRequest request,
			@PathVariable("goods_id") long goodsId,
			@RequestParam(value = "distributor_id", required = false) Long distributorIdParam,
			@FlexibleBody(required = false) JsonNode body) {
		Map<?, ?> jwt = requireOperatorJwt(request);
		long companyId = resolveCompanyId(jwt);
		long distributorId = resolveDistributorId(jwt, distributorIdParam);
		return ResponseEntity.ok(
				ApiResult.ok(adminService.saveDecoration(companyId, goodsId, distributorId, body)));
	}

	@Operation(
			summary = "分页获取当前商品已配置的参数列表（供商品PC端装修选择）",
			description = "路径兼容传 goods_id 或 item_id；返回参数名称、参数分类、参数值，支持分页及按参数分类/参数名称筛选。")
	@GetMapping(value = "/{goods_id}/params", name = "获取商品已配置参数列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getGoodsParams(
			HttpServletRequest request,
			@PathVariable("goods_id") long goodsId,
			@RequestParam(value = "page", required = false, defaultValue = "1") int page,
			@RequestParam(value = "pageSize", required = false, defaultValue = "20") int pageSize,
			@RequestParam(value = "attribute_category_id", required = false) Long attributeCategoryId,
			@RequestParam(value = "attribute_name", required = false) String attributeName,
			@RequestParam(value = "country_code", required = false, defaultValue = "zh-CN") String countryCode) {
		Map<?, ?> jwt = requireOperatorJwt(request);
		long companyId = resolveCompanyId(jwt);
		return ResponseEntity.ok(
				ApiResult.ok(
						adminService.getItemParamsPage(
								companyId,
								goodsId,
								attributeCategoryId,
								attributeName,
								page,
								pageSize,
								countryCode)));
	}

	@Operation(
			summary = "批量查询对比商品参数矩阵（供商品PC端装修产品对比）",
			description = "只查询对比商品；当前商品列由前端根据已选参数自行渲染。缺失参数填「不支持」，同参数多值用「 / 」拼接。")
	@PostMapping(value = "/compare-params", name = "批量查询对比商品参数矩阵")
	public ResponseEntity<ApiResult<Map<String, Object>>> compareItemParams(
			HttpServletRequest request, @FlexibleBody(required = false) JsonNode body) {
		Map<?, ?> jwt = requireOperatorJwt(request);
		long companyId = resolveCompanyId(jwt);
		return ResponseEntity.ok(ApiResult.ok(adminService.compareItemParams(companyId, body)));
	}

	private static Map<?, ?> requireOperatorJwt(HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		return ud;
	}

	private static long resolveCompanyId(Map<?, ?> jwt) {
		long companyId = parseNonNegativeLong(jwt.get("company_id"));
		if (companyId <= 0L) {
			throw new BadRequestException("company_id 缺失或无效");
		}
		return companyId;
	}

	private static long resolveDistributorId(Map<?, ?> jwt, Long distributorIdParam) {
		String opType = jwt.get("operator_type") != null ? jwt.get("operator_type").toString().trim() : "";
		if ("distributor".equalsIgnoreCase(opType)) {
			long jwtDist = parseNonNegativeLong(jwt.get("distributor_id"));
			if (jwtDist > 0L) {
				return jwtDist;
			}
		}
		return distributorIdParam != null && distributorIdParam > 0L ? distributorIdParam : 0L;
	}

	private static long parseNonNegativeLong(Object raw) {
		if (raw instanceof Number n) {
			return Math.max(0L, n.longValue());
		}
		if (raw instanceof String s && StringUtils.hasText(s)) {
			try {
				return Math.max(0L, Long.parseLong(s.trim()));
			} catch (NumberFormatException ignored) {
				return 0L;
			}
		}
		return 0L;
	}
}
