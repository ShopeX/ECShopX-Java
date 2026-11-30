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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更改用户名和头像请求体（5 键），对应
 * {@code OperatorsController.updateUserData} 经 {@code CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver}
 * 合并后读取的 pwd/repwd/logintype/username/head_portrait。query 与 JSON body 双通道，同名键 body 覆盖 query；
 * {@code @FlexibleBody} 缺省 required=true：空体报「请求体不能为空」。
 * username/head_portrait 原始透传（仅 hasText 时落库）；pwd/repwd 仅 logintype≠admin 且 pwd 非 null 时校验。
 */
@Schema(
		name = "CompanysOperatorUpdateDataBody",
		description = "更改用户名和头像请求体（5 键；query 与 body 双通道等价合并，同名键 body 优先）")
public class CompanysOperatorUpdateDataBodyDoc {

	@Schema(description = "用户名（原始透传；仅 trim 非空白时更新 operators.username）", example = "店员甲")
	public String username;

	@Schema(description = "头像 URL（原始透传；仅 trim 非空白时更新 operators.head_portrait）", example = "https://cdn.example/avatar.png")
	public String head_portrait;

	@Schema(
			description =
					"新密码（可选；stringVal trim 空白归 null）。logintype≠admin 且非 null 时校验复杂度"
							+ "（≥8 位、数字/字母/特殊字符至少两种、不含空白与中文），不符报长文案；落库 BCrypt",
			example = "Abc12345")
	public String pwd;

	@Schema(description = "确认密码（pwd 参与校验时须与 pwd 相等，否则「密码不一致」）", example = "Abc12345")
	public String repwd;

	@Schema(description = "登录类型（可选；\"admin\" 时跳过密码复杂度/一致性校验）", example = "staff")
	public String logintype;
}