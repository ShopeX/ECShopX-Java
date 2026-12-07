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
 * 仅 OpenAPI 文档；砍价助力业务失败信封（**HTTP 仍 200**）。
 *
 * <p>证据：服务抛 ResourceException；promotions front advice 只处理 BadRequestException，
 * 故落到 {@code GlobalExceptionHandler} + 类级 {@code @DingoResponse(resource = DINGO)}
 * → {@code {"data":{message,status_code:422}}}（无 code/msg/errors 键）。
 *
 * <p>可证文案（i18n，默认 zh_CN；随请求语言切换）：
 * <ul>
 *   <li>助力活动id不能为空. / 活动id格式不正确 / 发起砍价活动用户id必填 / 微信openid必填
 *       —— **多条以全角逗号「，」拼接**后一次性抛出</li>
 *   <li>bargain_id={id}的砍价活动不存在（动态 id）</li>
 *   <li>活动已过期，期待您的下次参与！</li>
 *   <li>您已经助力过啦！</li>
 *   <li>助力活动不存在！（无 user_bargains 行）</li>
 *   <li>助力活动已结束，期待您的下次参与！（is_ordered=true）</li>
 *   <li>助力活动已完成，期待您的下次参与！（已砍额度 ≥ 可砍总额）</li>
 *   <li>助力活动已完成，不能继续助力！（cutprice_range 空/解析失败/无未用槽位/更新影响行数≠1）</li>
 *   <li>砍价金额格式不正确（槽位 cut 非正整数）</li>
 * </ul>
 */
@Schema(
		name = "PromotionsFrontBargainLogBizFailEnvelope",
		description = "砍价助力业务失败信封（HTTP 200，data.status_code=422）")
public class PromotionsFrontBargainLogBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontBargainLogBizFailDataDoc data;

	@Schema(name = "PromotionsFrontBargainLogBizFailData")
	public static class PromotionsFrontBargainLogBizFailDataDoc {

		@Schema(
				description = "错误文案（i18n；校验类多条以全角逗号拼接，见类注释）",
				example = "您已经助力过啦！")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}