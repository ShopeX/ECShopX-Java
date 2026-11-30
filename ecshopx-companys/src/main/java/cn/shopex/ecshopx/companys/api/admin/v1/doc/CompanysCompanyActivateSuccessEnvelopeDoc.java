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
 * 仅 OpenAPI 文档；系统激活成功信封，对应
 * {@code ApiResult.ok(CompanyActivatePersistenceService.activateAfterLicense(fullParams))}：
 * data=新建资源包行 15 键（{@code resourceRowToSnakeMap}；active_code 为加密串；
 * issue_id/goods_code/product_code 本链路未提供，恒空串）。
 */
@Schema(name = "CompanysCompanyActivateSuccessEnvelope")
public class CompanysCompanyActivateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建资源包（15 键）")
	public CompanysCompanyActivateDataDoc data;

	@Schema(name = "CompanysCompanyActivateData")
	public static class CompanysCompanyActivateDataDoc {

		@Schema(description = "资源包 id（自增）", example = "10")
		public Long resource_id;

		@Schema(description = "资源包名称（{门店数}店版）", example = "1店版")
		public String resource_name;

		@Schema(description = "公司 id（JWT 注入）", example = "1")
		public Long company_id;

		@Schema(description = "企业 id（companys.eid；null 归空串）", example = "")
		public String eid;

		@Schema(description = "ShopEx 通行证 uid（companys.passport_uid，激活前置校验非空）", example = "10001")
		public String passport_uid;

		@Schema(description = "资源门店数（许可证 store；缺省 1；0 报「激活门店数有误」）", example = "1")
		public Integer shop_num;

		@Schema(description = "可用门店数（初始等于 shop_num）", example = "1")
		public Integer left_shop_num;

		@Schema(description = "资源来源（本接口固定 purchased；库枚举 demo 试用/purchased 购买/gift 赠品）", example = "purchased")
		public String source;

		@Schema(description = "可用天数（许可证 days 缺省 5；failure_time 存在时=floor((failure_time-now)/86400)；0 报「激活天数有误！」）", example = "365")
		public Integer available_days;

		@Schema(description = "激活时间（Unix 秒，服务端当前时间）", example = "1700000000")
		public Long active_at;

		@Schema(description = "过期时间（Unix 秒 = active_at + available_days*86400）", example = "1731536000")
		public Long expired_at;

		@Schema(description = "激活码（**加密串**（Discuz authcode 风格），非入参明文）", example = "a1B2c3D4e5F6g7H8")
		public String active_code;

		@Schema(description = "在线开通工单号（本链路未提供，恒空串）", example = "")
		public String issue_id;

		@Schema(description = "商品 code（本链路未提供，恒空串）", example = "")
		public String goods_code;

		@Schema(description = "基础系统 code（本链路未提供，恒空串）", example = "")
		public String product_code;
	}
}