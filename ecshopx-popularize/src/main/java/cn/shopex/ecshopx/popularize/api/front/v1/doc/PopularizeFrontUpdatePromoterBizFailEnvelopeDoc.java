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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新推广员业务失败信封（**HTTP 仍 200**）。
 *
 * <p>证据：类级 {@code @DingoResponse(resource = DINGO)} →
 * {@code GlobalExceptionHandler.handleResourceByAnnotation} → {@code dingoStyleError(msg, embedded ?? 422, businessCode)}
 * → {@code ResponseEntity.ok({"data":{message,status_code}})}（无 code/msg 键）。
 * 本入口唯一可证 ResourceException 文案：{@code PromoterShopStatusUpdateService.updatePromoterShop}
 * 在 company_id+user_id+is_promoter=1+disabled=0 LIMIT 1 查无时抛「当前推广员无权限」。
 *
 * <p>本入口 {@code badRequest = DINGO_400} 分支（{@code data.status_code=400}）不可达：
 * {@code updatePromoterShop} 的「参数错误」要求 userId 空白/非数字/≤0，而控制器已先校验为正 Long；
 * {@code FlexibleBody(required = false)} 使空体/非法 JSON 回落 null 而不抛「请求体不能为空」；
 * 非法 JSON（HTTP 400 标准 ApiResult「请求体格式错误」）同样被 required=false 吞掉。
 */
@Schema(
		name = "PopularizeFrontUpdatePromoterBizFailEnvelope",
		description = "更新推广员业务失败信封（HTTP 200，data.status_code=422）")
public class PopularizeFrontUpdatePromoterBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizeFrontUpdatePromoterBizFailDataDoc data;

	@Schema(name = "PopularizeFrontUpdatePromoterBizFailData")
	public static class PopularizeFrontUpdatePromoterBizFailDataDoc {

		@Schema(description = "错误文案，固定「当前推广员无权限」（本入口唯一可证 ResourceException）", example = "当前推广员无权限")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}