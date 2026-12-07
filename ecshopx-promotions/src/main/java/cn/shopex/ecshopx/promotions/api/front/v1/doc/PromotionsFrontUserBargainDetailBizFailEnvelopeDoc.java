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
 * 仅 OpenAPI 文档；砍价详情**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>可证文案（默认 zh_CN）：
 * <ul>
 *   <li>**助力活动id不能为空.** —— i18n {@code promotions.bargain.bargain_activity_id_required}，
 *       bargain_id 缺失/空白（控制器内唯一一条校验，拼接后去掉尾部分隔符）</li>
 *   <li>**此活动不存在！** —— i18n {@code promotions.bargain.activity_not_exist}，
 *       按主键查无活动，或活动 company_id 与请求公司不一致</li>
 *   <li>**数据解析失败** —— 服务内硬编码；cutprice_range / people_range / help_pics /
 *       coupon_discount_desc / member_discount_desc 为非法 JSON 或类型不符时抛出</li>
 * </ul>
 *
 * <p>**注意**：bargain_id / user_id 走 {@code LeadingNumberParser}（取前导数字），
 * **非数字不报错而是取 0**，因此「格式错误」不会成为失败分支，只会导致查无活动。
 */
@Schema(
		name = "PromotionsFrontUserBargainDetailBizFailEnvelope",
		description = "砍价详情业务失败信封（HTTP 200，data.status_code=422）")
public class PromotionsFrontUserBargainDetailBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontUserBargainDetailBizFailDataDoc data;

	@Schema(name = "PromotionsFrontUserBargainDetailBizFailData")
	public static class PromotionsFrontUserBargainDetailBizFailDataDoc {

		@Schema(
				description = "错误文案（助力活动id不能为空. / 此活动不存在！ / 数据解析失败）",
				example = "此活动不存在！")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}