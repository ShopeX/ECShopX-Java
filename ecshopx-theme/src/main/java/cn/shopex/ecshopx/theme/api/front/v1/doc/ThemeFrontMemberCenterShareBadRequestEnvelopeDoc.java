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

package cn.shopex.ecshopx.theme.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；会员中心分享**缺少 company_id**信封（**HTTP 仍 200**，类级
 * {@code badRequest = DINGO_400} → Dingo {@code {"data":{message,status_code}}}）。
 *
 * <p>同一文案「缺少company_id」有**两种嵌入状态码**：
 * <ul>
 *   <li>**422** —— 匿名（无 H5 claims）且 query company_id 缺省/空白（构造时显式传入 422）</li>
 *   <li>**400** —— 有 claims 但 H5_COMPANY_ID 属性缺失/空白/非数字/≤0（默认 400）</li>
 * </ul>
 *
 * <p>匿名且 company_id 非数字或 ≤0 **不报错**，返回 data=[]。
 */
@Schema(
		name = "ThemeFrontMemberCenterShareBadRequestEnvelope",
		description = "缺少 company_id（HTTP 200；匿名缺参 422，claims 分支 400）")
public class ThemeFrontMemberCenterShareBadRequestEnvelopeDoc {

	@Schema(description = "错误详情")
	public ThemeFrontMemberCenterShareBadRequestDataDoc data;

	@Schema(name = "ThemeFrontMemberCenterShareBadRequestData")
	public static class ThemeFrontMemberCenterShareBadRequestDataDoc {

		@Schema(description = "错误文案，固定「缺少company_id」", example = "缺少company_id")
		public String message;

		@Schema(
				description = "嵌入状态码（**匿名缺参 422；claims 分支 400**；HTTP 均为 200）",
				example = "422",
				allowableValues = {"400", "422"})
		public Integer status_code;
	}
}
