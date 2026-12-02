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

package cn.shopex.ecshopx.im.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；设置店铺美洽客服配置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ImController.setDistributorMeiQia}：mergeInputLikeFlexibleResolver（application/json 时 query + body 合并，
 * body 覆盖同名键；非 JSON 仅取 body，null → 空 map）；company_id 取 JWT（null/≤0 → ForbiddenException「未激活」→ HTTP 200 包装 403）。
 * 前置：公司 is_distributor_open 归一须 true（否则 Resource「未开启店铺独立客服」→ 包装 422）。
 * channel 必填（trim；仅 single/multi；缺失/空白/其他 → BadRequest「店铺客服渠道必填」，类级 DINGO_FIXED → 包装 422）；
 * channel=single 时 common 必填（缺失/空白 →「店铺客服链接必填」）；wxapp/h5/app/aliapp/pc 可选（存储 trim，null → ""）。
 * **path distributor_id 原样作 Redis 键段**（本方法不做 0/空拒绝，与读取端点的前导数字解析不同）。
 * {@code MeiqiaConfigService.saveDistributorMeiQia}：写 Redis im:meiqia:distributor:{companyId}:{distributor_id}（channel + meiqia_url 6 键）。
 */
@Schema(
		name = "ImMeiqiaDistributorSetBody",
		description = "设置店铺美洽客服配置入参（channel 必填；single 时 common 必填；JSON 时同名 query 键被 body 覆盖）")
public class ImMeiqiaDistributorSetBodyDoc {

	@Schema(
			description = "客服渠道（必填；trim；仅 single 统一链接/multi 分端链接；缺失/空白/其他 → 包装 422「店铺客服渠道必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "single")
	public String channel;

	@Schema(description = "通用客服链接（channel=single 必填，缺失/空白 → 包装 422「店铺客服链接必填」；其他渠道可选；存储 trim，null → \"\"）")
	public String common;

	@Schema(description = "微信小程序客服链接（可选；存储 trim，null → \"\"）")
	public String wxapp;

	@Schema(description = "H5 客服链接（可选；存储 trim，null → \"\"）")
	public String h5;

	@Schema(description = "APP 客服链接（可选；存储 trim，null → \"\"）")
	public String app;

	@Schema(description = "支付宝小程序客服链接（可选；存储 trim，null → \"\"）")
	public String aliapp;

	@Schema(description = "PC 客服链接（可选；存储 trim，null → \"\"）")
	public String pc;
}