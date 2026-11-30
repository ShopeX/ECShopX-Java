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
 * 仅 OpenAPI 文档；重置密码请求体（3 键），对应
 * {@code OperatorsController.resetPassword} 经 {@code CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver}
 * 合并后读取的 account/code/newpassword（stringVal trim）。query 与 JSON body 双通道，同名键 body 覆盖 query；
 * {@code @FlexibleBody(required=false)}：空体/非法 JSON/非对象根静默忽略，纯 query 亦可。
 */
@Schema(
		name = "CompanysOperatorResetPasswordBody",
		description = "重置密码请求体（3 键；query 与 body 双通道等价合并，同名键 body 优先；body 可整体省略）")
public class CompanysOperatorResetPasswordBodyDoc {

	@Schema(
			description = "手机号（账号；trim 后须匹配 ^1\\d{10}$，否则「手机号码错误」）",
			example = "13800000000")
	public String account;

	@Schema(
			description = "短信验证码（须与 Redis admin-forget:{mobile} 一致，命中即消费删除；不符「验证码错误」）",
			example = "123456")
	public String code;

	@Schema(
			description =
					"新密码（复杂度：≥8 位、非纯数字/纯小写/纯大写/纯特殊字符、不含空白与中文，"
							+ "即数字/字母/特殊字符至少两种；不符报「密码至少8位以上，至少由数字、字母或特殊字符中两种及以上方式组成」）",
			example = "Abc12345")
	public String newpassword;
}