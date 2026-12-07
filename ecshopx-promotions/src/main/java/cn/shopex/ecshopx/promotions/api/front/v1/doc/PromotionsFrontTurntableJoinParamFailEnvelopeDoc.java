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
 * 仅 OpenAPI 文档；参与大转盘（GET 兼容）**参数/业务规则失败**信封
 * （**HTTP 仍 200**，类级 {@code badRequest = DINGO_400} → {@code {"data":{message,status_code:400}}}，无 errors）。
 *
 * <p>可证文案（i18n messages.properties，默认 zh_CN；按校验顺序）：
 * <ul>
 *   <li>requestId 缺失或格式不正确 —— 控制器：requestId 空白；服务：trim 后为空或长度 &gt;64</li>
 *   <li>错误，活动不存在或id错误 —— activity_id 缺失/空白/非 long；或 activity_type 非 wheel</li>
 *   <li>抽奖活动已结束 —— end_time ≤ now</li>
 *   <li>抽奖活动未开始 —— begin_time &gt; now</li>
 *   <li>已达到活动抽奖次数上限 —— 插单前预检 total_count ≥ limit_total（limit_total&gt;0 时）</li>
 *   <li>已达到每日抽奖次数上限 —— 插单前预检 day_count ≥ limit_day（limit_day&gt;0 时）</li>
 *   <li>用户积分不足 —— point_member.point &lt; cost_value</li>
 *   <li>积分扣减失败，请稍后重试 —— 扣积分抛错且回查非 SUCCESS（同时回滚次数与库存预占）</li>
 * </ul>
 *
 * <p>**注意**：活动查无（id+company_id）走 {@code ResourceException} → 嵌入 **422**，
 * 与上面「非 long / 非 wheel」的 400 同文案但不同码，见 BizFail 信封。
 */
@Schema(
		name = "PromotionsFrontTurntableJoinParamFailEnvelope",
		description = "参与大转盘参数/规则失败信封（HTTP 200，data.status_code=400）")
public class PromotionsFrontTurntableJoinParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontTurntableJoinParamFailDataDoc data;

	@Schema(name = "PromotionsFrontTurntableJoinParamFailData")
	public static class PromotionsFrontTurntableJoinParamFailDataDoc {

		@Schema(description = "错误文案（见类注释列举的可达分支）", example = "requestId 缺失或格式不正确")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}