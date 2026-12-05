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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 用户券详情会话/模板失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据（front UserDiscountController.getUserDiscountDetail）：
 * claims 缺失/user_id 非正/company 属性缺陷 → 「删除卡券失败，信息有误」；
 * claims.mobile 与会员表 region_mobile/mobile 均空白（resolveMobileForUserDiscountContextOrThrow）→ 「获取优惠券失败，信息有误」；
 * 券模板查无（loadDetailForUserCard）→ 「该优惠券已失效」；SWEEP 条码生成失败 → 「兑换券信息生成失败」。
 */
@Schema(
		name = "KaquanFrontUserCardDetailBizFailEnvelope",
		description = "用户券详情失败包装信封（HTTP 200，data.status_code=422）")
public class KaquanFrontUserCardDetailBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public KaquanFrontUserCardDetailBizFailDataDoc data;

	@Schema(name = "KaquanFrontUserCardDetailBizFailData")
	public static class KaquanFrontUserCardDetailBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举）", example = "获取优惠券失败，信息有误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}