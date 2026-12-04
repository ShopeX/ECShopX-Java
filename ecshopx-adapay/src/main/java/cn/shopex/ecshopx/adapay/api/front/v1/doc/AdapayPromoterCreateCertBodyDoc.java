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
 * 仅 OpenAPI 文档；新建分销员认证请求体（**@FlexibleBody required=true**：非 JSON CT 且无任何参数 → 嵌入 400「请求体不能为空」；**JSON CT 非法 JSON → 真实 500 {code:500,msg:服务器内部错误}**（JsonProcessingException → handleException 兜底，非 400））。
 * 合并：query/form 折叠先入 + body putAll 覆盖。四字段读取 toString+trim（null → 空串）。
 * 校验顺序：tel_no 11 位纯数字 → card_id 非空 → cert_id 恰 18 位 → card_name 非空且 ≤15 字符（codePoint）→ cert_id 正则（^[1-9]\d{5}(19|20)\d{2}[01]\d[0123]\d\d{3}[X\d]$）。
 */
@Schema(name = "AdapayPromoterCreateCertBody")
public class AdapayPromoterCreateCertBodyDoc {

	@Schema(description = "手机号（11 位纯数字；否则 422 手机号码必须是11位）", requiredMode = Schema.RequiredMode.REQUIRED, example = "13800138000")
	public String tel_no;

	@Schema(description = "银行卡号（非空即可，无格式校验；否则 422 银行账号必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "6222020200112233445")
	public String card_id;

	@Schema(description = "身份证号（恰 18 位 + 格式正则；否则 422 身份证号必须是18位 / 身份证号码格式错误）", requiredMode = Schema.RequiredMode.REQUIRED, example = "110101199003077758")
	public String cert_id;

	@Schema(description = "开户人姓名（非空且 ≤15 字符；否则 422 开户人姓名必填且不能超过15个字符）", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
	public String card_name;
}
