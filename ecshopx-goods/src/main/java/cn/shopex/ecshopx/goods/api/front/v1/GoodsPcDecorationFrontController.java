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

package cn.shopex.ecshopx.goods.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.goods.service.pcdecoration.GoodsPcDecorationFrontService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@SecurityRequirements
@Tag(name = "H5/PC-商品PC装修", description = "C 端商品详情 PC 装修区块聚合查询（支持 item_id 与 url_key）")
@RestController("goodsFrontV1GoodsPcDecoration")
@RequestMapping("/api/v1/h5app/wxapp/goods")
public class GoodsPcDecorationFrontController {

	private final GoodsPcDecorationFrontService frontService;

	public GoodsPcDecorationFrontController(GoodsPcDecorationFrontService frontService) {
		this.frontService = frontService;
	}

	@Operation(
			summary = "获取商品PC端装修区块（C端）",
			description =
					"支持路径传数字 item_id 或商品 URL 别名 url_key；"
							+ "返回 View-Ready 挂件列表，轻挂件已注水完毕，商品评价标记 lazy=true 由前端按需加载。")
	@GetMapping(value = "/items/{item_id}/pc-decoration", name = "获取商品PC端装修区块")
	public ResponseEntity<ApiResult<Map<String, Object>>> getPcDecoration(
			HttpServletRequest request,
			@PathVariable("item_id") String itemIdOrSlug,
			@RequestParam(value = "goods_id", required = false) Long goodsId,
			@RequestParam(value = "distributor_id", required = false, defaultValue = "0") long distributorId) {
		long companyId = parseCompanyIdFromRequest(request);
		return ResponseEntity.ok(
				ApiResult.ok(
						frontService.getFrontDecoration(
								companyId, itemIdOrSlug, goodsId, distributorId)));
	}

	private static long parseCompanyIdFromRequest(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return companyId;
	}
}
