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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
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
@Tag(name = "管理端-商品PC装修", description = "商品编辑组件式 PC 端装修区块配置回显、保存与草稿预览")
@RestController("goodsAdminV1GoodsPcDecoration")
@RequestMapping("/api/v1/goods/items")
public class GoodsPcDecorationAdminController {

	private final GoodsPcDecorationAdminService adminService;

	public GoodsPcDecorationAdminController(GoodsPcDecorationAdminService adminService) {
		this.adminService = adminService;
	}

	@Operation(summary = "获取商品PC端装修配置（返回保存态 widgets 与预览态 resolved）")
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

	@Operation(summary = "保存商品PC端装修配置（支持 version 乐观锁）")
	@PutMapping(value = "/{goods_id}/pc-decoration", name = "保存商品PC端装修配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveDecoration(
			HttpServletRequest request,
			@PathVariable("goods_id") long goodsId,
			@RequestParam(value = "distributor_id", required = false) Long distributorIdParam,
			@FlexibleBody(required = false) Map<String, Object> body) {
		Map<?, ?> jwt = requireOperatorJwt(request);
		long companyId = resolveCompanyId(jwt);
		long distributorId = resolveDistributorId(jwt, distributorIdParam);
		if (distributorId == 0L && body != null && body.get("distributor_id") != null) {
			distributorId = parseNonNegativeLong(body.get("distributor_id"));
		}
		return ResponseEntity.ok(
				ApiResult.ok(adminService.saveDecoration(companyId, goodsId, distributorId, body)));
	}

	@Operation(summary = "预览商品PC端装修草稿（不落库，返回注水结果）")
	@PostMapping(value = "/{goods_id}/pc-decoration/preview", name = "预览商品PC端装修草稿")
	public ResponseEntity<ApiResult<Map<String, Object>>> previewDecoration(
			HttpServletRequest request,
			@PathVariable("goods_id") long goodsId,
			@FlexibleBody(required = false) Map<String, Object> body) {
		Map<?, ?> jwt = requireOperatorJwt(request);
		long companyId = resolveCompanyId(jwt);
		return ResponseEntity.ok(
				ApiResult.ok(adminService.previewDecoration(companyId, goodsId, body)));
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
