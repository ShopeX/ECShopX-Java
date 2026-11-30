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
 * 仅 OpenAPI 文档；激活门店成功信封，对应
 * {@code ApiResult.ok({status: toResourceStatusMap(res)})}（控制器 :266-270）。
 * 证据：{@code WxShopsSetResourceService.setShopResource}（:56-117，@Transactional）+
 * {@code toResourceStatusMap}（:119-137，恒 15 键）+ {@code Resources} 域字段。
 * 换绑资源包（resource_id 与门店现值不同）：门店 resource_id/expired_at/updated 更新 →
 * 资源包余量条件减 1（余量不足 → 422）→ 回显减后资源包；同资源包重复激活不减余量。
 * 每次成功均插 resources_op_log（op_type=occupy，op_num=1）。
 */
@Schema(name = "CompanysWxShopsSetResourceSuccessEnvelope")
public class CompanysWxShopsSetResourceSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "激活结果（恒 1 键 status，值为资源包状态对象）")
	public CompanysWxShopsSetResourceDataDoc data;

	@Schema(name = "CompanysWxShopsSetResourceData")
	public static class CompanysWxShopsSetResourceDataDoc {

		@Schema(description = "资源包状态（恒 15 键，CompanysWxShopsResourceStatus）")
		public CompanysWxShopsResourceStatusDoc status;
	}

	@Schema(
			name = "CompanysWxShopsResourceStatus",
			description = "资源包状态回显（恒 15 键；换绑时为余量减 1 后重查值，同资源包重复激活为原值）")
	public static class CompanysWxShopsResourceStatusDoc {

		@Schema(description = "资源包 id", example = "5")
		public Long resource_id;

		@Schema(description = "资源包名称", example = "门店资源包")
		public String resource_name;

		@Schema(description = "公司 id", example = "100")
		public Long company_id;

		@Schema(description = "企业 id（可 null）", example = "")
		public String eid;

		@Schema(description = "passport uid（可 null）", example = "")
		public String passport_uid;

		@Schema(description = "资源门店数", example = "10")
		public Integer shop_num;

		@Schema(description = "可用门店数（换绑成功后为减 1 值）", example = "9")
		public Integer left_shop_num;

		@Schema(description = "资源来源（demo 开通试用 / purchased 购买 / gift 赠品）", example = "purchased")
		public String source;

		@Schema(description = "可用天数", example = "365")
		public Integer available_days;

		@Schema(description = "激活时间（Unix 秒）", example = "1700000000")
		public Long active_at;

		@Schema(description = "过期时间（Unix 秒）", example = "4701945600")
		public Long expired_at;

		@Schema(description = "激活码（可 null）", example = "")
		public String active_code;

		@Schema(description = "在线开通工单号（可 null）", example = "")
		public String issue_id;

		@Schema(description = "商品 code（可 null）", example = "")
		public String goods_code;

		@Schema(description = "基础系统 code（可 null）", example = "")
		public String product_code;
	}
}