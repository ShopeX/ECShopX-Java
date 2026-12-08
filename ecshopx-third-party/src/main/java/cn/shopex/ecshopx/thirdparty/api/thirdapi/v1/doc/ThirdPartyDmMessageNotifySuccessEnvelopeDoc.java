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

package cn.shopex.ecshopx.thirdparty.api.thirdapi.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；达摩消息订阅回调成功信封（**HTTP 200，外层只有 data 一个键**，无 code/msg）。
 *
 * <p>data 三形态：
 * <ul>
 *   <li>**忽略/无动作**：{@code {status:true, noop:true}}（非卡模板同步主题）</li>
 *   <li>**适配器 noop**：{@code {status:true, noop:true, company_id:N}}
 *       （modify/delete 缺 card_id，或 modify 时本地无该卡）</li>
 *   <li>**卡行**：create/modify 返回 **72 键标准卡行 + status:true**；
 *       delete 返回 **{card_id, company_id, status:true}**</li>
 * </ul>
 */
@Schema(
		name = "ThirdPartyDmMessageNotifySuccessEnvelope",
		description = "达摩消息回调成功信封（HTTP 200；外层仅 data）")
public class ThirdPartyDmMessageNotifySuccessEnvelopeDoc {

	@Schema(description = "处理结果（卡行 / noop 对象）")
	public DataDoc data;

	@Schema(
			name = "ThirdPartyDmMessageNotifyData",
			description = "卡模板同步结果：72 键卡行 + status；或 noop 对象；或删除结果 {card_id,company_id,status}")
	public static class DataDoc extends ThirdPartyDmCardRowDocSupport.Row {

		@Schema(description = "处理成功标志（**服务侧恒追加 true**）", example = "true")
		public Boolean status;

		@Schema(
				description = "**条件键**：无动作标志（非同步主题 / 缺 card_id / 本地无该卡时为 true；卡行形态无此键）",
				example = "true")
		public Boolean noop;
	}
}