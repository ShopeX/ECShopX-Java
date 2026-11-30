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
 * 仅 OpenAPI 文档；系统激活请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code CompanysController.active}（query 首个非空白值 + body 覆盖后取 4 键白名单
 * active_code/shop_num/source/available_days）→ {@code CompanyLicenseCreateService.createCompanyLicense}
 * （**仅 active_code 被读取**；shop_num/source/available_days 透传但服务端未消费，
 * 门店数/天数/来源以许可证网关结果为准）。
 */
@Schema(
		name = "CompanysCompanyActivateBody",
		description =
				"系统激活请求体（4 键白名单；仅 active_code 生效，其余 3 键被控制器收集但服务端忽略；"
						+ "company_id/passport_uid 取自 JWT 与企业行）")
public class CompanysCompanyActivateBodyDoc {

	@Schema(
			description = "激活码（必填；toString 后 trim 非空，缺失/null/空白报「激活信息有误」HTTP 200+422；"
					+ "送许可证网关校验（SaaS/独立部署两条链路），成功后加密入库）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "ABCD-1234-EFGH-5678")
	public String active_code;

	@Schema(description = "门店数（**声明但忽略**：控制器收集后服务端未读取；实际门店数取许可证 store，缺省 1）", example = "1")
	public Object shop_num;

	@Schema(description = "资源来源（**声明但忽略**：服务端未读取；入库 source 固定 purchased）", example = "purchased")
	public String source;

	@Schema(description = "可用天数（**声明但忽略**：服务端未读取；实际天数取许可证 days 缺省 5，failure_time 存在时重算）", example = "365")
	public Object available_days;
}