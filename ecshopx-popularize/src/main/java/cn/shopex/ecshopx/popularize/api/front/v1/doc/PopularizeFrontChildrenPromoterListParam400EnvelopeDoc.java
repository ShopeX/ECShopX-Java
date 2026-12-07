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
 * 仅 OpenAPI 文档；下级推广员参数失败信封（**HTTP 仍 200**，popularize front DINGO_400：
 * BadRequestException → {"data":{message,status_code:400}}，无 code/msg/errors 键）。
 * 唯一可证文案（PromoterController.parsePageOrPageSize / PromoterFrontChildrenPromoterListService）：参数错误
 * （page/pageSize 非整数或 <1；服务层 companyId/authUserId≤0）。
 * claims.user_id 缺失/非 Long/≤0 → 真实 401（unauthorized=true 固定文案，「还未授权，请授权手机号」不透出）。
 */
@Schema(
		name = "PopularizeFrontChildrenPromoterListParam400Envelope",
		description = "下级推广员参数失败信封（HTTP 200，data.status_code=400）")
public class PopularizeFrontChildrenPromoterListParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizeFrontChildrenPromoterListParam400DataDoc data;

	@Schema(name = "PopularizeFrontChildrenPromoterListParam400Data")
	public static class PopularizeFrontChildrenPromoterListParam400DataDoc {

		@Schema(description = "错误文案，固定 参数错误", example = "参数错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}