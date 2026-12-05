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
 * 仅 OpenAPI 文档；H5 买单核销成功信封（标准 ApiResult，front UserDiscountController.ConsumCard）。
 * 证据：{@code UserDiscountConsumCardService.consumePayBillCard}（@Transactional）→ userConsumeCardUpdate
 * 返回 {status:true}（UPDATE 命中 status IN (1,4) 守卫，ECX-10899 防并发双核销）；控制器再包一层 → data={status:{status:true}}。
 * 更新未命中/复查无行 → 内层 status=false（HTTP 200 软失败，见 KaquanFrontConsumeSoftFailEnvelope）。
 */
@Schema(name = "KaquanFrontConsumeCardSuccessEnvelope")
public class KaquanFrontConsumeCardSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "双层 status 包裹（外层控制器 Map.of(\"status\", result)，内层服务结果）")
	public KaquanFrontConsumeStatusWrapDoc data;

	@Schema(name = "KaquanFrontConsumeStatusWrap")
	public static class KaquanFrontConsumeStatusWrapDoc {

		@Schema(description = "核销结果（true 成功；false 更新未命中/复查无行，软失败）", example = "true")
		public Boolean status;
	}
}