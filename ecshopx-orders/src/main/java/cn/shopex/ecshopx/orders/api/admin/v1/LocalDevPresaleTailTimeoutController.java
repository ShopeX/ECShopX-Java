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

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleTailTimeoutService;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 本机冒烟专用：xxl.job 关闭时手动触发预售尾款超时扫描。
 * 仅 {@code ecshopx.is-dev-mode=true} 注册。
 */
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@RestController("ordersAdminV1LocalDevPresaleTailTimeout")
@RequestMapping("/api/v1")
@ConditionalOnProperty(name = "ecshopx.is-dev-mode", havingValue = "true")
public class LocalDevPresaleTailTimeoutController {

	private final OrderPresaleTailTimeoutService orderPresaleTailTimeoutService;

	public LocalDevPresaleTailTimeoutController(
			OrderPresaleTailTimeoutService orderPresaleTailTimeoutService) {
		this.orderPresaleTailTimeoutService = orderPresaleTailTimeoutService;
	}

	@PostMapping(
			value = "/local/presale/tail-timeout/run",
			name = "本机触发预售尾款超时",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> run(
			@RequestParam(value = "limit", required = false, defaultValue = "50") int limit) {
		int now = (int) (System.currentTimeMillis() / 1000L);
		int closed = orderPresaleTailTimeoutService.processTimeoutOrders(now, Math.max(1, limit));
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("now", now);
		data.put("closed", closed);
		return ApiResult.ok(data);
	}
}
