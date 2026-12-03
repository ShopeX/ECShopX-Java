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
 * 仅 OpenAPI 文档；大转盘详情成功信封（标准 ApiResult，TurntableController.getLuckyDrawDetail）。
 * data = 详情对象（恒 15 键，见 PromotionsTurntableDetailRow）。
 * id 缺失/空白/0/≤0 → 422「错误，活动id必传」；非数字 → 422「活动ID格式错误」；查无 → 422「错误，id为：{id} 的活动不存在」。
 * country_code 决定多语言 langTag。副作用：无（只读 + 卡券/券包 lookup）；GET 不触发 @ShopLog。
 * @Activated(routeAlias="promotions.turntable.detail.get")。
 */
@Schema(name = "PromotionsTurntableDetailSuccessEnvelope")
public class PromotionsTurntableDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "大转盘详情（恒 15 键）")
	public PromotionsTurntableDetailRowDoc data;
}
