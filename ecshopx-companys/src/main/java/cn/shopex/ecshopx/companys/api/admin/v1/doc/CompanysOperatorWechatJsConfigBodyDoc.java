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
 * 仅 OpenAPI 文档；前台获取 JsSDK 请求体（2 键），对应
 * {@code WxappController.getDistributorJsConfig} 读取的 url/company_id。
 * {@code @FlexibleBody(required=false)}：解析器允许空体，但控制器 body=null 即报「当前页面url必填」。
 * url trim 非空白必填；company_id 须正整数（parseRequiredCompanyId）。
 */
@Schema(
		name = "CompanysOperatorWechatJsConfigBody",
		description = "前台获取 JsSDK 请求体（2 键；body 事实必填，空体报「当前页面url必填」）")
public class CompanysOperatorWechatJsConfigBodyDoc {

	@Schema(
			description = "当前页面 URL（必填：body=null/url=null/trim 空白均报「当前页面url必填」；参与 JsSDK 签名）",
			example = "https://h5.example.com/page?a=1")
	public String url;

	@Schema(
			description =
					"租户 ID（必填正整数：null/≤0/空白/\"0\" 报「当前页面companyId必填」；非数值报「companyId 格式错误」）",
			example = "100")
	public Long company_id;
}