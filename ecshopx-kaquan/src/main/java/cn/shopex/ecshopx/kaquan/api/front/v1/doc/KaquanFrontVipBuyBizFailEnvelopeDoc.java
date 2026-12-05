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
 * 仅 OpenAPI 文档；H5 会员卡购买业务失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据（front VipGradeController.buyDataVipGrade → VipGradeOrderBuyCreateService.createDataForBuy）固定文案：
 * vip_grade_id/card_type 空白 → 「会员卡购买失败.」；claims 缺失/user_id 非正/company 缺陷 → 「购买信息有误」；
 * 手机号三级解析全空 → 「购买信息有误」；vip_grade_id 非 Long/超 Int/查无 → 「没有该会员卡」；is_disabled → 「会员卡已禁用」；
 * 已是 svip 购非 svip → 「已购买更高等级会员卡」；price_list 空/非法/无匹配 card_type 档 → 「购买失败」；
 * createDataForBuy 结果空/无 order_id → 「购买失败」。
 * 支付通道失败走 BadRequest 嵌入 400（见 KaquanFrontVipBuyParam400Envelope）。
 */
@Schema(
		name = "KaquanFrontVipBuyBizFailEnvelope",
		description = "会员卡购买业务失败包装信封（HTTP 200，data.status_code=422）")
public class KaquanFrontVipBuyBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public KaquanFrontVipBuyBizFailDataDoc data;

	@Schema(name = "KaquanFrontVipBuyBizFailData")
	public static class KaquanFrontVipBuyBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举）", example = "已购买更高等级会员卡")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}