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


package cn.shopex.ecshopx.adapay.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；编辑分销员认证请求体（**@FlexibleBody required=true**：非 JSON CT 且参数全空 → 嵌入 400「请求体不能为空」；JSON CT 非法 JSON → 真实 500 handleException 兜底）。
 * member_id 必填（缺失/null/空白 → 422「认证ID必传」；非数字 → 422「开户信息不存在」；本租户无行 → 422「开户信息不存在」）。四业务字段校验同创建（顺序：手机 11 位 → 卡号非空 → 身份证 18 位 → 姓名 ≤15 字符 → 身份证正则）。
 * **不读取 user_id（与创建/查询不同）**；仅 company_id 门槛。
 */
@Schema(name = "AdapayPromoterUpdateCertBody")
public class AdapayPromoterUpdateCertBodyDoc {

	@Schema(description = "认证会员行 id（本租户 adapay_member.id）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Object member_id;

	@Schema(description = "手机号（11 位纯数字）", requiredMode = Schema.RequiredMode.REQUIRED, example = "13800138000")
	public String tel_no;

	@Schema(description = "银行卡号（非空即可）", requiredMode = Schema.RequiredMode.REQUIRED, example = "6222020200112233445")
	public String card_id;

	@Schema(description = "身份证号（恰 18 位 + 格式正则）", requiredMode = Schema.RequiredMode.REQUIRED, example = "110101199003077758")
	public String cert_id;

	@Schema(description = "开户人姓名（非空且 ≤15 字符）", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
	public String card_name;
}
