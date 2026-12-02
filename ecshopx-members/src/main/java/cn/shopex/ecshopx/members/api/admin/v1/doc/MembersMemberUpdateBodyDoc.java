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
 * 仅 OpenAPI 文档；更新会员信息请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code MembersController.updateMemberInfo}（:431-479）merged(query+body，body 覆盖)：
 * user_id 必填（缺失/null/空白 → 422「缺少会员id」；非 long/≤0 → 422「会员id格式错误」）；
 * 仅 disabled/remarks/name 三键透传服务（其余键忽略）。
 * {@code AdminMemberUpdateMemberInfoService.updateMemberInfo}（:51-112）：disabled 宽松布尔归一；
 * remarks null→null 否则字符串；name 经 fixedEncryptMobile 加密入库。
 * company_id 由 DualJwtSupport.requireCompanyId 注入（缺失 → 401 包装，非请求字段）。
 * 双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "MembersMemberUpdateBody",
		description = "更新会员信息请求体（user_id 必填；仅 disabled/remarks/name 生效，其余键忽略）")
public class MembersMemberUpdateBodyDoc {

	@Schema(
			description = "会员 user_id（必填正整数；缺失/null/空白 → 422「缺少会员id」；非 long/≤0 → 422「会员id格式错误」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Long user_id;

	@Schema(
			description = "是否禁用（可选；宽松布尔：null/空白/\"0\"/数字 0 → false，其余 → true；触发新客系统标签 reconcile）",
			example = "false")
	public Object disabled;

	@Schema(
			description = "备注（可选；null → 置 null，否则字符串化入库）",
			example = "VIP 客户")
	public String remarks;

	@Schema(
			description = "昵称（可选；经 fixedEncryptMobile 加密入库；members_info 行不存在 → 422「未查询到更新数据」）",
			example = "张三")
	public String name;
}