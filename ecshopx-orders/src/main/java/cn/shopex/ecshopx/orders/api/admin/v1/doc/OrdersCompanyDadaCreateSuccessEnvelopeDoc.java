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
 * 仅 OpenAPI 文档；创建达达同城配成功信封（**标准 ApiResult**，{@code ResponseEntity.ok(ApiResult.ok(data))}，
 * CompanyRelDadaController.createCompanyRelDada:72）。data 恒 15 键（toSnakeCaseApiMap:177-195，company_rel_dada 行）。
 * 服务（CompanyRelDadaAdminCreateService.createCompanyRelDada:50-120，@Transactional）：按 company_id upsert（selectOne LIMIT 1 → INSERT 或 UPDATE）；
 * status=false 且 is_open=true 且（无行 || 行 source_id 空白 || mobile 与 email 均宽松不等）→ DadaMerchantRegisterPort.registerMerchant
 * （缺省 NoOp：ecshopx.thirdparty.dada.http-enabled=false 原样返回既有 source_id，不发 HTTP；true 时 POST {host}/merchantApi/merchant/add，MD5 大写签名，返回 result 作为新 source_id）。
 * UPDATE 0 行 → 嵌入 422「未查询到更新数据」。
 * 失败（HTTP 200 Dingo 422）：校验文案见 OrdersCompanyDadaCreateBody；达达 HTTP 启用时另有
 * 达达开放平台未配置 appKey 或 appSecret / 达达商户注册请求失败 / 达达接口无响应 / {达达 status 动态文案，缺省 达达商户注册失败} /
 * 达达接口未返回 result / 达达商户注册调用异常: {msg}。
 * 副作用：INSERT/UPDATE company_rel_dada + 条件第三方达达注册 API + @ShopLog 非 GET 操作员日志（ShopLogInterceptor.afterCompletion）。
 * @Activated(routeAlias="company.dada.create")。
 */
@Schema(name = "OrdersCompanyDadaCreateSuccessEnvelope")
public class OrdersCompanyDadaCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "达达同城配关联行（恒 15 键）")
	public OrdersCompanyDadaCreateDataDoc data;

	@Schema(name = "OrdersCompanyDadaCreateData")
	public static class OrdersCompanyDadaCreateDataDoc {

		@Schema(description = "自增 ID（INSERT 后回填）", example = "1")
		public Long id;

		@Schema(description = "公司 ID（JWT company_id）", example = "1")
		public Long company_id;

		@Schema(description = "达达商户编号（可 null；status=false 未传 source_id 且未注册时为 null，更新路径覆盖既有值）", example = "1239307635")
		public String source_id;

		@Schema(description = "企业全称", example = "示例企业有限公司")
		public String enterprise_name;

		@Schema(description = "企业地址", example = "示例路 1 号")
		public String enterprise_address;

		@Schema(description = "商户手机号", example = "13800000000")
		public String mobile;

		@Schema(description = "商户城市名称", example = "上海市")
		public String city_name;

		@Schema(description = "联系人姓名", example = "张三")
		public String contact_name;

		@Schema(description = "联系人电话", example = "13900000000")
		public String contact_phone;

		@Schema(description = "邮箱地址", example = "shop@example.com")
		public String email;

		@Schema(description = "运费承担方（布尔；false 商家承担 / true 买家承担）", example = "false")
		public Boolean freight_type;

		@Schema(description = "创建时间（Unix 秒；INSERT 写入，UPDATE 保留）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；每次写入刷新）", example = "1700000000")
		public Integer updated;

		@Schema(description = "开通状态（布尔；false 未开通过 / true 已开通过）", example = "false")
		public Boolean status;

		@Schema(description = "是否开启（布尔）", example = "true")
		public Boolean is_open;
	}
}