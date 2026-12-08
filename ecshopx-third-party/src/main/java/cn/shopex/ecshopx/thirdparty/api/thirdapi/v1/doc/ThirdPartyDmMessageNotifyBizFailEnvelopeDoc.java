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
 * 仅 OpenAPI 文档；达摩消息订阅回调**业务失败**信封（**HTTP 仍 200**，类级 resource=DINGO / badRequest=DINGO_422）。
 *
 * <p>已知来源：
 * <ul>
 *   <li>路径 companyId ≤ 0 → BadRequestException「companyId must be positive」</li>
 *   <li>content 非合法 JSON 对象字符串 → 「content is not valid JSON object: {细节}」</li>
 *   <li>下游标准卡创建/更新失败 → ResourceException（如创建失败请重试 / 未查询到更新数据）</li>
 * </ul>
 */
@Schema(
		name = "ThirdPartyDmMessageNotifyBizFailEnvelope",
		description = "达摩消息回调业务失败（HTTP 200，data.status_code=422）")
public class ThirdPartyDmMessageNotifyBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public DataDoc data;

	@Schema(name = "ThirdPartyDmMessageNotifyBizFailData")
	public static class DataDoc {

		@Schema(
				description = "错误文案",
				example = "companyId must be positive",
				allowableValues = {
					"companyId must be positive",
					"数据创建失败，请稍后重试",
					"数据更新失败，请稍后重试",
					"未查询到更新数据"
				})
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}