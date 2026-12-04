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


package cn.shopex.ecshopx.supplier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；审核供应商请求体（**@FlexibleBody(required=false) Map**；读取 id/is_check/audit_remark；
 * wx_openid 被 merge 读取但**结果丢弃（不生效）**）。各键 body 含该键时优先，否则同名 query/form 参数。
 * id/is_check 宽松解析：数字截断/字符串 Long.parseLong，**非法/空白 → 0**；audit_remark toString+trim。
 * company_id 取 Operator JWT（缺失/空白/非数字/≤0 → 422「company_id 无效」）。
 */
@Schema(name = "SupplierCheckBody")
public class SupplierCheckBodyDoc {

	@Schema(description = "供应商ID（宽松解析，非法 → 0；**不校验存在性**：UPDATE 影响 0 行 → 200 成功 data=true）", example = "5")
	public Object id;

	@Schema(description = "审核结果（**必填非 0**（0/缺失/非法 → 422「请选择审核结果」）；语义 1=通过 2=拒绝（**其他非零值也原样落库**）；=2 时 audit_remark 必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Object is_check;

	@Schema(description = "审核备注（trim；is_check=2 时**必填非空**，否则 422「请输入审核备注」；其他值可省，落库空串）", example = "资质齐全")
	public String audit_remark;

	@Schema(description = "微信 openid（**读取但丢弃，不更新任何字段（实现如此）**）")
	public String wx_openid;
}
