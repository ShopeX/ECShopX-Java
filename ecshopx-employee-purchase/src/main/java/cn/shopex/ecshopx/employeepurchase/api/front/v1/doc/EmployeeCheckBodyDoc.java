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
 * 仅 OpenAPI 文档；员工校验 JSON 请求体（@FlexibleBody required=false Map，读取键按 auth_type 分支）。auth_type：email → email/vcode 必填；mobile/qr_code → mobile 必填（字面 member_mobile 占位替换 claims.mobile）；account → account/auth_code 必填；其他 → 422 请选择正确的验证方式。activity_id>0 → 活动企业集合；否则 enterprise_id/distributor_id 过滤（account 无企业时限定未绑定 user_id=0）。
 */
@Schema(name = "EmployeeCheckBody")
public class EmployeeCheckBodyDoc {

	@Schema(description = "验证方式（必填；email/mobile/qr_code/account，大小写不敏感）", example = "mobile")
	public String auth_type;

	@Schema(description = "手机号（mobile/qr_code 必填；member_mobile 占位 → claims.mobile）", example = "13800138000")
	public String mobile;

	@Schema(description = "账号（account 必填）", example = "staff01")
	public String account;

	@Schema(description = "密码（account 必填；与员工行 auth_code 明文比对）", example = "pass123")
	public String auth_code;

	@Schema(description = "邮箱（email 必填；须含 @，按后缀匹配企业）", example = "staff@example.com")
	public String email;

	@Schema(description = "邮箱验证码（email 必填；Redis 校验即消耗）", example = "123456")
	public String vcode;

	@Schema(description = "活动 id（>0 → 活动企业集合过滤）", example = "5")
	public String activity_id;

	@Schema(description = "企业 id（>0 单企业过滤）", example = "2")
	public String enterprise_id;

	@Schema(description = "店铺 id（正 Integer 过滤）", example = "1")
	public String distributor_id;
}
