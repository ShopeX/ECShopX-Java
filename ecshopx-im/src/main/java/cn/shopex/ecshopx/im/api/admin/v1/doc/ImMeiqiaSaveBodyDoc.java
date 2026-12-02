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
 * 仅 OpenAPI 文档；保存 im（美洽）配置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ImController.meiqiaUpdate}：mergeInputLikeFlexibleResolver（application/json 时 query + body 合并，
 * body 覆盖同名键；非 JSON 仅取 body，null → 空 map）；company_id 取 JWT（null/≤0 → ForbiddenException「未激活」→ HTTP 200 包装 403）。
 * channel 必填（trim；仅 single/multi；缺失/空白/其他 → BadRequest「客服渠道必填」，类级 DINGO_FIXED → HTTP 200 包装 422）；
 * channel=single 时 common 必填（缺失/空白 →「客服链接必填」）；
 * is_distributor_open **键必须存在且非空白**（否则「是否开启店铺独立客服必填」）；
 * is_open/is_distributor_open 经 normalizeMeiqiaBoolean（仅 Boolean TRUE 或字符串严格 "true" → true；**数字 1 不为 true**）。
 * {@code MeiqiaConfigService.saveImInfo}：meiqia_url 6 键 trimField（null → ""）；写 Redis im:meiqia:{companyId}；返回 getInfo 结果。
 */
@Schema(
		name = "ImMeiqiaSaveBody",
		description = "保存 im 配置入参（channel/is_distributor_open 必填；single 时 common 必填；JSON 时同名 query 键被 body 覆盖）")
public class ImMeiqiaSaveBodyDoc {

	@Schema(
			description = "客服渠道（必填；trim；仅 single 统一链接/multi 分端链接；缺失/空白/其他 → 包装 422「客服渠道必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "single")
	public String channel;

	@Schema(description = "通用客服链接（channel=single 必填，缺失/空白 → 包装 422「客服链接必填」；其他渠道可选；存储 trim，null → \"\"）")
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

	@Schema(description = "开启状态（可选；仅 Boolean true 或字符串严格 \"true\" → true，数字 1 不为 true；缺省 false）", example = "true")
	public Object is_open;

	@Schema(
			description = "店铺独立客服开关（**键必须存在且非空白**，否则 → 包装 422「是否开启店铺独立客服必填」；归一仅 Boolean true/字符串严格 \"true\" → true）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "false")
	public Object is_distributor_open;
}