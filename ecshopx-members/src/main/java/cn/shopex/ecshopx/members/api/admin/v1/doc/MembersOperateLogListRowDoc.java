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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；会员操作日志行（恒 9 键）。
 * 证据：{@code AdminMemberOperateLogListService.gerMemberOperateLogList}（:67-80）逐键写入；
 * 类型来自 {@code MemberOperateLog} 域（表 member_operate_log）。
 */
@Schema(name = "MembersOperateLogListRow")
public class MembersOperateLogListRowDoc {

	@Schema(description = "日志主键 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "会员 user_id", example = "1001")
	public Long user_id;

	@Schema(description = "操作类型（缺省 mobile）", example = "mobile")
	public String operate_type;

	@Schema(description = "备注（nullable）", example = "")
	public String remarks;

	@Schema(description = "变更前数据（JSON 字符串；nullable）", example = "")
	public String old_data;

	@Schema(description = "变更后数据（JSON 字符串；nullable）", example = "")
	public String new_data;

	@Schema(description = "操作人（nullable）", example = "")
	public String operater;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Long created;
}