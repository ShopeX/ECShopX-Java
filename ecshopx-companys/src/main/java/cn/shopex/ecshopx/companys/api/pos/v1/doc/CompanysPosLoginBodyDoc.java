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

package cn.shopex.ecshopx.companys.api.pos.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；POS 账号登录请求体（{@code @FlexibleBody Map}，**required 默认 true**）。
 *
 * <p>解析器按 Content-Type 分支：**application/json 读原始 body**（空 body → 「请求体不能为空」）；
 * **其它 Content-Type 走 request 参数表**（form-urlencoded，**query 参数同样参与**），
 * 参数表为空同样报「请求体不能为空」。JSON 分支**不合并 query**。
 *
 * <p>控制器**只读取 employee_no 与 password 两键**（其余忽略；null → 空串）。
 *
 * <p>employee_no：trim 后非空且 **长度 ≤ 30**；库列 collation 为 utf8mb4_unicode_ci（大小写不敏感）。
 * password：**原样比较，不 trim**；与可逆密文解密结果 equals。
 */
@Schema(
		name = "CompanysPosLoginBody",
		description = "POS 登录请求体（employee_no + password；body 不可为空）")
public class CompanysPosLoginBodyDoc {

	@Schema(
			description = "员工号（**必填**；trim 后非空且长度 ≤ 30；库列大小写不敏感）",
			example = "A01")
	public Object employee_no;

	@Schema(
			description = "密码（**必填**；**不 trim**，与解密后的明文精确比较）",
			example = "Passw0rd!")
	public Object password;
}