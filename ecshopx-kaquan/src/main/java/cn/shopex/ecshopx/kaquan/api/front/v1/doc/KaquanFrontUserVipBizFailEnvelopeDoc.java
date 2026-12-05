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
 * 仅 OpenAPI 文档；H5 用户付费会员状态失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据：{@code VipGradeController.getUserVipGrade}——claims 缺失/claims.user_id 非正/company 属性缺陷/
 * 手机号三级解析（claims.mobile → 会员表 region_mobile → mobile）全空白
 * → ResourceException「获取会员信息失败，信息有误」（本端点四处校验共用同一文案）。
 */
@Schema(
		name = "KaquanFrontUserVipBizFailEnvelope",
		description = "用户付费会员状态失败包装信封（HTTP 200，data.status_code=422）")
public class KaquanFrontUserVipBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public KaquanFrontUserVipBizFailDataDoc data;

	@Schema(name = "KaquanFrontUserVipBizFailData")
	public static class KaquanFrontUserVipBizFailDataDoc {

		@Schema(description = "错误文案，固定：获取会员信息失败，信息有误", example = "获取会员信息失败，信息有误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}