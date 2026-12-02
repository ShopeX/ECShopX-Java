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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；修改卡券库存成功信封（标准 ApiResult，DiscountCardController.updateCardStore）。
 * data 固定 {status:true}；**幂等空操作亦此形态**（card_id null/空白/非整数/查无行时服务直接返回）。
 * 副作用（事务）：更新 kaquan_discount_cards.quantity（increase 加 / reduce 减并钳制不低于已领取数）；
 * 类级 @ShopLog 于非 GET 完成后写操作员日志；无异步/第三方调用。
 */
@Schema(name = "DiscountCardStoreUpdateSuccessEnvelope")
public class DiscountCardStoreUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "修改结果")
	public DiscountCardStoreUpdateDataDoc data;

	@Schema(name = "DiscountCardStoreUpdateData")
	public static class DiscountCardStoreUpdateDataDoc {

		@Schema(description = "固定 true（含 card_id 缺失/非法/查无行的静默空操作）", example = "true")
		public Boolean status;
	}
}