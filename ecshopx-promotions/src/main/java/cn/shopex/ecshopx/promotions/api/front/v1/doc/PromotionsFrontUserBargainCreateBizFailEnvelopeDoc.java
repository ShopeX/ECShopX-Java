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
 * 仅 OpenAPI 文档；参与砍价**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>可证文案（i18n messages.properties，默认 zh_CN；按校验顺序）：
 * <ul>
 *   <li>**bargain_id为{原串}的砍价活动不存在！** —— bargain_id 缺失/空白/非数字/≤0，
 *       或按 (bargain_id, company_id) 查无（ECX-10934 跨公司同样视为不存在）；
 *       **{原串} 为 trim 后的原始入参**（缺失时为空串）；插入撞唯一键、插入后回查为空也用此文案</li>
 *   <li>**活动已结束，期待您的下次参与！** —— end_time &lt; now</li>
 *   <li>**活动暂未开始，敬请等待！** —— begin_time &gt; now</li>
 *   <li>**砍价活动人数配置无效** —— people_range 为空/非法 JSON，或 min/max 非正、max &lt; min</li>
 *   <li>**助力活动已完成，不能继续助力！** —— 刀位数组序列化失败，或回读 cutprice_range 非法 JSON</li>
 * </ul>
 *
 * <p>本端点**不抛 BadRequestException**（类级 badRequest=NONE），故无真实 400 分支。
 */
@Schema(
		name = "PromotionsFrontUserBargainCreateBizFailEnvelope",
		description = "参与砍价业务失败信封（HTTP 200，data.status_code=422）")
public class PromotionsFrontUserBargainCreateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontUserBargainCreateBizFailDataDoc data;

	@Schema(name = "PromotionsFrontUserBargainCreateBizFailData")
	public static class PromotionsFrontUserBargainCreateBizFailDataDoc {

		@Schema(
				description = "错误文案（见类注释列举的可达分支；活动不存在时含原始 bargain_id）",
				example = "bargain_id为12的砍价活动不存在！")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}