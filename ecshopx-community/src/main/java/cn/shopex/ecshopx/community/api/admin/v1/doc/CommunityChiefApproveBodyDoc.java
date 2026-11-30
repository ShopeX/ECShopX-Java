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

package cn.shopex.ecshopx.community.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；团长申请审批请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code CommunityChiefController.approve} → {@code CommunityChiefApprovalService.approve}。
 * JSON 时 query 与 body 合并（body 同名键优先）；distributor_id 缺失再兜底读 query。
 */
@Schema(
		name = "CommunityChiefApproveBody",
		description =
				"团长申请审批请求体（3 个被读取键；approve_status 必填 1/2；=2 时 refuse_reason 必填；"
						+ "JSON 时同名 query 与 body 等价、body 优先）")
public class CommunityChiefApproveBodyDoc {

	@Schema(
			description =
					"审批结果（整数或数字字符串；仅 1 同意 / 2 驳回；缺失/空白/非整数/其他值均报「审批状态必填」HTTP 200+422）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object approve_status;

	@Schema(
			description = "拒绝原因（approve_status=2 时必填：trim 后非空否则「拒绝原因必填」HTTP 200+422；trim 后落库；=1 时忽略）",
			example = "资料不完整")
	public String refuse_reason;

	@Schema(
			description =
					"店铺 id（**仅 distributor JWT 读取**：宽松整数解析，缺失/非法按 0；非 distributor JWT 忽略入参恒 0；"
							+ "参与申请行定位 company_id+distributor_id+apply_id）",
			example = "12")
	public Object distributor_id;
}