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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；开户列表行，对应运行时 {@code AdapayMemberListRowDto}
 * （SnakeCase + Include.ALWAYS：null 也输出键，7 键稳定）。
 */
@Schema(name = "AdapayMemberListRow", description = "开户列表行（7 键，null 值仍输出键）")
public class AdapayMemberListRowDoc {

	@Schema(description = "开户会员主键（adapay_member.id）", nullable = true, example = "1")
	public Long id;

	@Schema(description = "租户公司 id", nullable = true, example = "1")
	public Long company_id;

	@Schema(description = "所在地（member.location）", nullable = true)
	public String location;

	@Schema(description = "姓名（解密后明文；DataPass 屏蔽态 person 行脱敏）", nullable = true, example = "李四")
	public String user_name;

	@Schema(description = "会员类型：person / corp", nullable = true, example = "person")
	public String member_type;

	@Schema(description = "操作者类型（distributor / dealer 等）", nullable = true, example = "distributor")
	public String operator_type;

	@Schema(
			description = "法人姓名（解密后明文；屏蔽态脱敏；person 行取 user_name 同值）",
			nullable = true,
			example = "李四")
	public String legal_person;
}