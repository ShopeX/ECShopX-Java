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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；团长申请信息 data（**多态：无申请行 → 仅 {approve_status:-1}**；命中最新申请行 → 恒 11 键）。
 * 查询：company_id+user_id+distributor_id 精确，created_at DESC LIMIT 1。approve_status：0 未审批/1 同意/2 驳回（DB 缺省 0；无行 -1）。只读。
 */
@Schema(name = "CommunityApplyInfoData")
public class CommunityApplyInfoDataDoc {

	@Schema(description = "申请 id（**条件键：有申请行才出现**）", example = "1")
	public Long apply_id;

	@Schema(description = "公司 id（条件键）", example = "1")
	public Long company_id;

	@Schema(description = "店铺 id（条件键；缺省 0）", example = "0")
	public Integer distributor_id;

	@Schema(description = "用户 id（条件键）", example = "1001")
	public Long user_id;

	@Schema(description = "团长名（条件键）", example = "张三")
	public String chief_name;

	@Schema(description = "团长手机号（条件键）", example = "13800138000")
	public String chief_mobile;

	@Schema(description = "附加字段（条件键；JSON 字符串原样透传）", nullable = true)
	public String extra_data;

	@Schema(description = "审批状态（恒写入；0 未审批/1 同意/2 驳回；**无申请行 → -1**）", example = "0")
	public Integer approve_status;

	@Schema(description = "驳回原因（条件键；可 null）", nullable = true)
	public String refuse_reason;

	@Schema(description = "创建时间秒（条件键）", example = "1767225600")
	public Integer created_at;

	@Schema(description = "更新时间秒（条件键）", example = "1767225600")
	public Integer updated_at;
}
