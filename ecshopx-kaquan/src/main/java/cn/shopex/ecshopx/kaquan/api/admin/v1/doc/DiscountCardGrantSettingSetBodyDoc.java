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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存优惠券发放管理配置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code DiscountCardController.setCouponCardGrantSetting} → {@code DiscountCardCreateRequestMergeService.merge}
 * （query/form 全量 + JSON body 非 null 键覆盖 + Activated 选店 distributor_id 最后写回）→
 * {@code CouponCardGrantSettingWriteService.save}：仅读取 coupons/limit_cycle/grant_per_user_total/grant_total 四键，
 * 字符串化后 Redis putAll（key=coupongrantset{company_id}）；其余键（含 Activated 注入的 distributor_id）不读取。
 * company_id 取 JWT Number 且 >0（否则真实 401 包装 401001）。
 * coupons：PHP falsy（null/false/0/"0"/空串/空集合/空 Map）→ 存空串，否则 String.valueOf；
 * 其余三键：null → 空串，否则 String.valueOf（optionalFieldString）。
 */
@Schema(
		name = "DiscountCardGrantSettingSetBody",
		description =
				"保存优惠券发放管理配置入参（仅 coupons/limit_cycle/grant_per_user_total/grant_total 被读取；"
						+ "query/form 与 JSON body 合并，body 覆盖；值原样字符串化存 Redis）")
public class DiscountCardGrantSettingSetBodyDoc {

	@Schema(
			description =
					"优惠券发放配置（任意 JSON 值；PHP falsy——null/false/0/\"0\"/空串/空集合/空 Map——时存空串，否则 String.valueOf 原样字符串化）",
			example = "1")
	public Object coupons;

	@Schema(description = "限制周期（null → 空串，否则 String.valueOf 原样字符串化存储）", example = "1")
	public Object limit_cycle;

	@Schema(description = "每人发放总量（null → 空串，否则 String.valueOf 原样字符串化存储）", example = "1")
	public Object grant_per_user_total;

	@Schema(description = "发放总量（null → 空串，否则 String.valueOf 原样字符串化存储）", example = "100")
	public Object grant_total;
}