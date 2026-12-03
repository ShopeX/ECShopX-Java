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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；百旺发票配置设置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code InvoiceController.setBaiwangInvoiceSetting}（:248-264）：merged = query/form 参数先入，
 * JSON body 后入（**同名键 body 覆盖 query/form**）；company_id 由 Operator JWT 注入（Redis 键维度）。
 * 服务校验（BaiwangInvoiceSettingService.checkInvoiceSetting:176-235，isLooseEmpty:244-264
 * null/false/0/"0"/空串/空集合/空 Map 均视为空）：
 * appKey/appSecret 必填且须字符串（「AppKey不能为空」/「AppKey 必须是字符串」/「AppSecret不能为空」/「AppSecret 必须是字符串」）；
 * username/orgAuthCode/taxNo 必填（「用户名不能为空」/「机构认证码不能为空」/「税号不能为空」）；
 * taxNo 须 ^[0-9A-Z]{15,20}$（「税号格式不正确」）；
 * tax_rate 可选 0..1（「税率必须在0到1之间」，缺省 0.03）；api_url/token_url 可选 http/https 含 host
 * （「API地址格式不正确」/「Token地址格式不正确」，缺省环境配置或沙箱地址）。
 * 校验失败经控制器转 ResourceException → HTTP 200 嵌入 422。
 */
@Schema(
		name = "OrdersBaiwangInvoiceSettingSetBody",
		description = "百旺发票配置设置请求体（5 键必填 + 9 键可选；可改经 query/form 传递，JSON body 同名键覆盖 query/form）")
public class OrdersBaiwangInvoiceSettingSetBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "百旺 appKey（必填；loose 空〔null/false/0/\"0\"/空串/空集合/空 Map〕→ 422「AppKey不能为空」；非字符串 → 422「AppKey 必须是字符串」）",
			example = "example-app-key")
	public Object appKey;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "百旺 appSecret（必填；loose 空 → 422「AppSecret不能为空」；非字符串 → 422「AppSecret 必须是字符串」）",
			example = "example-app-secret")
	public Object appSecret;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "百旺账号用户名（必填；loose 空 → 422「用户名不能为空」）",
			example = "example-user")
	public Object username;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "组织授权码（必填；loose 空 → 422「机构认证码不能为空」）",
			example = "example-org-auth-code")
	public Object orgAuthCode;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "销售方税号（必填；loose 空 → 422「税号不能为空」；须 15-20 位大写字母/数字 → 否则 422「税号格式不正确」）",
			example = "91310000MA1FL0000X")
	public Object taxNo;

	@Schema(description = "百旺账号密码（可选；键缺失 → 空串存储）", example = "")
	public Object password;

	@Schema(description = "终端号（可选；缺省空串）", example = "")
	public Object terminal;

	@Schema(description = "手机号（可选；缺省空串）", example = "")
	public Object mobile;

	@Schema(description = "开票人（可选；缺省空串）", example = "张三")
	public Object drawer;

	@Schema(description = "收款人（可选；缺省空串）", example = "李四")
	public Object payee;

	@Schema(description = "复核人（可选；缺省空串）", example = "王五")
	public Object checker;

	@Schema(description = "税率（可选；数字 0..1，非数字/越界/NaN → 422「税率必须在0到1之间」；缺省 0.03；存储为去尾零字符串）", example = "0.03")
	public Object tax_rate;

	@Schema(description = "百旺 API 地址（可选；非空时须 http/https 且含 host，否则 422「API地址格式不正确」；"
			+ "缺省环境配置，再缺省沙箱 https://sandbox-openapi.baiwang.com/router/rest）", example = "https://sandbox-openapi.baiwang.com/router/rest")
	public Object api_url;

	@Schema(description = "百旺 token 地址（可选；非空时须 http/https 且含 host，否则 422「Token地址格式不正确」；"
			+ "缺省环境配置，再缺省沙箱 https://sandbox-openapi.baiwang.com/auth/token）", example = "https://sandbox-openapi.baiwang.com/auth/token")
	public Object token_url;
}