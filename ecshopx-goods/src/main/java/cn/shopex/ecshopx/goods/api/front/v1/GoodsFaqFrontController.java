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
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.goods.service.faq.GoodsFaqFrontService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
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
@Tag(name = "H5-商品FAQ", description = "商品详情页 FAQ 组件展示（仅已发布且组件勾选）")
@RestController("goodsFrontV1GoodsFaq")
@RequestMapping("/api/v1/h5app/wxapp/goods")
public class GoodsFaqFrontController {

	private final GoodsFaqFrontService faqFrontService;

	public GoodsFaqFrontController(GoodsFaqFrontService faqFrontService) {
		this.faqFrontService = faqFrontService;
	}

	@Operation(
			summary = "商品FAQ列表（C端）",
			description =
					"方式B纯白名单：faq_ids 为商品组件勾选的有序列表（CSV，如 1003,1001）；未传/为空返回空列表。"
							+ "服务端只返回同时满足已关联该 goods_id 且 status=1（已发布）的 FAQ，并按 faq_ids 顺序返回；"
							+ "下架/未发布/已解绑/已删除自动过滤，FAQ 页新关联但商品未勾选的不展示。"
							+ "goods_id 与 item_id 二选一，优先 goods_id；仅传 item_id 时按 SKU 反查 SPU goods_id。")
	@GetMapping(value = "/faqs", name = "商品FAQ列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> list(
			HttpServletRequest request,
			@RequestParam(value = "goods_id", required = false) Long goodsId,
			@RequestParam(value = "item_id", required = false) Long itemId,
			@RequestParam(value = "faq_ids", required = false) String faqIdsRaw) {
		long companyId = parseCompanyIdFromRequest(request);
		List<Long> faqIds = parseFaqIds(faqIdsRaw);
		return ResponseEntity.ok(ApiResult.ok(faqFrontService.listForFront(companyId, goodsId, itemId, faqIds)));
	}

	private static List<Long> parseFaqIds(String raw) {
		if (!StringUtils.hasText(raw)) {
			return List.of();
		}
		List<Long> out = new ArrayList<>();
		for (String part : raw.split(",")) {
			String t = part.trim();
			if (!StringUtils.hasText(t)) {
				continue;
			}
			try {
				out.add(Long.parseLong(t));
			} catch (NumberFormatException e) {
				throw new BadRequestException("faq_ids 参数无效");
			}
		}
		return out;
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
