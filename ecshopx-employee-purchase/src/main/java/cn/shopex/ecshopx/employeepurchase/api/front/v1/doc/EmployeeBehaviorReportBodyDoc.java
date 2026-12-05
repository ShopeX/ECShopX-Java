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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；口令行为上报 JSON 请求体（@FlexibleBody required=false Map；body putAll 后 query putIfAbsent——**body 优先**）。读取键：behavior_type（scan/passphrase_verify）、activity_id、enterprise_id、passphrase_code（或 code 兜底）、visitor_key（匿名限流主体）。company_id/user_id 登录时服务端覆写；client_ip 服务端 putIfAbsent（XFF 首段/RemoteAddr）。
 */
@Schema(name = "EmployeeBehaviorReportBody")
public class EmployeeBehaviorReportBodyDoc {

	@Schema(description = "行为类型（必填 scan 或 passphrase_verify；其他 → 422）", example = "passphrase_verify")
	public String behavior_type;

	@Schema(description = "活动 id（宽松 Long）", example = "5")
	public String activity_id;

	@Schema(description = "企业 id（宽松 Long；须参与活动）", example = "2")
	public String enterprise_id;

	@Schema(description = "口令（passphrase_verify 必填；passphrase_code 优先，code 兜底）", example = "AB12CD34")
	public String passphrase_code;

	@Schema(description = "口令备用键（passphrase_code 空时生效）", example = "AB12CD34")
	public String code;

	@Schema(description = "访客标识（匿名限流主体；无则 IP）", example = "v-abc123")
	public String visitor_key;
}
