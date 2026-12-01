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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新线下收款账户请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code OfflineBankAccountController.update} merged(query/form + body，body 覆盖同名键) →
 * bank_account_name/bank_account_no/bank_name/china_ums_no/**is_default** 必填非空白（requireNonBlankMerged，
 * 缺失 → BadRequestException「收款账户名称必填」/「银行账号必填」/「开户银行必填」/「银联号必填」/「是否默认必填」，
 * 类级 badRequest=DINGO_400 → HTTP 200 + data.status_code=400）；pic/remark 空白归一 ""（blankToEmpty）；
 * is_default 仅字符串 "true" → 1，其余（含布尔 true、数字 1、"1"）→ 0；
 * id 经 parseAccountIdOrNullForUpdate：缺失/空白 → null、Number → longValue、非数字字符串 → ResourceException「未查询到更新数据」（422）；
 * country_code 缺省 zh-CN。四个银行字段入库前 trim；company_id 由 Operator JWT 注入（非请求字段）。
 * 双通道：同名 query/form 与 body 等价，body 覆盖。
 */
@Schema(
		name = "EspierOfflineBankAccountUpdateBody",
		description = "更新线下收款账户请求体（id/bank_account_name/bank_account_no/bank_name/china_ums_no/is_default 必填；pic/remark/country_code 可选）")
public class EspierOfflineBankAccountUpdateBodyDoc {

	@Schema(
			description = "账户主键 ID（更新成功必需；数字字符串或 JSON 数字均可；缺失/空白/非数字/无匹配行 → 嵌入 422「未查询到更新数据」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public String id;

	@Schema(
			description = "收款账户名称（必填；trim 后非空白，否则嵌入 400「收款账户名称必填」；入库前 trim；多语言字段）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "户名1")
	public String bank_account_name;

	@Schema(
			description = "银行账号（必填；trim 后非空白，否则嵌入 400「银行账号必填」；入库前 trim）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "12313123123")
	public String bank_account_no;

	@Schema(
			description = "开户银行（必填；trim 后非空白，否则嵌入 400「开户银行必填」；入库前 trim；多语言字段）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "中国工商银行")
	public String bank_name;

	@Schema(
			description = "银联号（必填；trim 后非空白，否则嵌入 400「银联号必填」；入库前 trim）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "102100000013")
	public String china_ums_no;

	@Schema(
			description = "是否默认账户（**必填非空白**，否则嵌入 400「是否默认必填」；仅字符串 \"true\" 记为默认，"
					+ "其余任意值——含布尔 true、数字 1、字符串 \"1\"、\"false\"——均按非默认处理；记为默认时先把本公司现有默认账户清为非默认）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "true")
	public String is_default;

	@Schema(description = "图片（可选；缺失/null/空白归一为空串）", example = "")
	public String pic;

	@Schema(description = "备注（可选；缺失/null/空白归一为空串；多语言字段）", example = "")
	public String remark;

	@Schema(
			description = "语言标签（可选，缺省/空白 zh-CN；如 zh-CN、en-CN、zh-TW、ja-JP、ru-RU、ar-SA）；决定多语言切片表后缀，"
					+ "更新后对该切片的 bank_account_name/bank_name/remark 做 upsert",
			example = "zh-CN")
	public String country_code;
}