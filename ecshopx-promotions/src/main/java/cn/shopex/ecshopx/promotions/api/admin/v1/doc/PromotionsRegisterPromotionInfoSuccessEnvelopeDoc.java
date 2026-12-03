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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；注册促销详情成功信封（标准 ApiResult，RegisterController.getRegisterInfo）。
 * data 双形态：查有（company+distributor 类型+id）→ 8-9 键行（复用 PromotionsRegisterPromotionListRow；
 * **不做多语言覆盖**，与列表不同）；id 空白/非数字/查无 → **空数组 []（无 422/500）**。
 * 副作用：无（只读 + 店铺格式化 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.register.get")。
 */
@Schema(name = "PromotionsRegisterPromotionInfoSuccessEnvelope")
public class PromotionsRegisterPromotionInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			ref = "#/components/schemas/PromotionsRegisterPromotionListRow",
			description = "详情行：查有为 8-9 键对象（全量键见 PromotionsRegisterPromotionListRow；DB 原值不多语言覆盖）；id 非法/查无 → **空数组 []**")
	public Object data;
}