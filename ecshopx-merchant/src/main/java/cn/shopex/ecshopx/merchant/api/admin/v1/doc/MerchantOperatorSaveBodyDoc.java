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

package cn.shopex.ecshopx.merchant.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；商户修改密码请求体（{@code MerchantOperatorController.readOperatorAccountParams:449-477}，仅读 operator_id/password 2 键）。
 * 双通道：query/form 参数（取首值）与 application/json body 同名键等价，JSON body 覆盖（显式 null 也覆盖为 null）；空 body 回落 query。
 * 校验（updateOperatorAccount:355-377）：operator_id **必填**（null/空白 → 422「operator_id必填」；trim parseLong 失败或 ≤0 → 422「未查询到更新数据」）；
 * password **必填**（null/空白/长度非 6-16 → 422「密码必须6-16位」；正则 (?i)^[_0-9a-z]{6,16}$ 不匹配 → 422「密码格式不正确」）。
 * JSON 非对象 → 422「请求体须为JSON对象」；解析失败 → 422「请求体JSON格式错误」。
 */
@Schema(name = "MerchantOperatorSaveBody")
public class MerchantOperatorSaveBodyDoc {

	@Schema(
			description =
					"账号 ID（**必填**；数字或数字字符串；null/空白 → 422「operator_id必填」；非数字/≤0 → 422「未查询到更新数据」）",
			example = "1")
	public Object operator_id;

	@Schema(
			description =
					"新密码（**必填**；6-16 位字母/数字/下划线，大小写不敏感正则 (?i)^[_0-9a-z]{6,16}$；缺失/空白/长度不符 → 422「密码必须6-16位」；含其他字符 → 422「密码格式不正确」）",
			example = "abc123456")
	public Object password;
}