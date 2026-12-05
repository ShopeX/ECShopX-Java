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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 删除用户券成功信封（标准 ApiResult，front UserDiscountController.DeleteUserCard）。
 * 证据：{@code UserDiscountUserRemoveCardService.removeUserReceivedCard}（@Transactional）——
 * company+user_id[+id][+code] selectOne；无行 → false；deleteById 命中 → true。
 * **单层 data={status:Boolean}**（区别核销端点双层包裹）；false 为软失败（HTTP 200）：
 * id 非 Long（控制器直接返回 false）/查无匹配行/删除未命中。
 */
@Schema(name = "KaquanFrontRemoveCardSuccessEnvelope")
public class KaquanFrontRemoveCardSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（单层）")
	public KaquanFrontRemoveCardDataDoc data;

	@Schema(name = "KaquanFrontRemoveCardData")
	public static class KaquanFrontRemoveCardDataDoc {

		@Schema(description = "true 已删除；false 软失败（id 非 Long/查无匹配/删除未命中，仍 HTTP 200）", example = "true")
		public Boolean status;
	}
}