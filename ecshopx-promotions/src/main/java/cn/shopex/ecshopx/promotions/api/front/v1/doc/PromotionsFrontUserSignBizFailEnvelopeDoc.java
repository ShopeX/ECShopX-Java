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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；用户签到**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>可证文案（服务内，默认 zh_CN）：
 * <ul>
 *   <li>**今日已签到** —— i18n {@code promotions.sign.error_already_signed_today}；
 *       按 (user_id, sign_date=Asia/Shanghai 今日) 已有记录（**该判重不带 company_id**）</li>
 *   <li>**未查询到相关会员信息** —— coupon 奖励时会员手机号为空</li>
 *   <li>**签到积分奖励配置无效** —— points 奖励的 prize_value 空/非正/非整数</li>
 *   <li>**签到优惠券奖励配置无效** —— coupon 奖励的 prize_value 空或非正整数</li>
 *   <li>**签到券包奖励配置无效** —— coupons 奖励的 prize_value 空或非正整数</li>
 * </ul>
 *
 * <p>发奖过程中下游服务（积分/领券/领包）抛出的 ResourceException 文案会原样透传，
 * 同样落在本 422 形态；事务回滚已写入的签到记录。
 */
@Schema(
		name = "PromotionsFrontUserSignBizFailEnvelope",
		description = "用户签到业务失败信封（HTTP 200，data.status_code=422）")
public class PromotionsFrontUserSignBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontUserSignBizFailDataDoc data;

	@Schema(name = "PromotionsFrontUserSignBizFailData")
	public static class PromotionsFrontUserSignBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举的可达分支）", example = "今日已签到")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}