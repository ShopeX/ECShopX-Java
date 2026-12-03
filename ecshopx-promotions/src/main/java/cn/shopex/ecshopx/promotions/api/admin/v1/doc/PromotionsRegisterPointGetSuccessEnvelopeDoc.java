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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；注册积分配置成功信封（标准 ApiResult，RegisterPointConfigService.getRegisterPointConfig）。
 * data 双形态：**Redis 键 registerPoint:{companyId}:{type} 缺失/空 → 默认恒 3 键 {is_open:false,point:0,type:"point"}**；
 * 命中 → **保存时写入的 JSON 原样透传**（保存端固定写 point/rebate，is_open/type 键存在才写；类型见字段说明）。
 * Redis 读失败 → 422「注册积分配置读取失败」；JSON 非法 → 422「注册积分配置格式错误」（硬编码中文）。
 * 副作用：无（只读 Redis）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.register.point.get")。
 */
@Schema(name = "PromotionsRegisterPointGetSuccessEnvelope")
public class PromotionsRegisterPointGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "配置（未配置默认 3 键；已配置为保存 payload 透传，恒含 point/rebate）")
	public PromotionsRegisterPointGetDataDoc data;

	@Schema(name = "PromotionsRegisterPointGetData")
	public static class PromotionsRegisterPointGetDataDoc {

		@Schema(description = "【默认恒在；已配置仅保存时传过该键才有】开关（保存原值透传，未归一）", example = "false")
		public Object is_open;

		@Schema(description = "注册赠送积分（默认 0；已配置：保存时字符串输入 → 整数字符串，数字输入 → 整数）", example = "10")
		public Object point;

		@Schema(description = "【默认恒在；已配置仅保存时传过该键才有】配置类型（保存原值透传；默认 \"point\"）", example = "point")
		public Object type;

		@Schema(description = "【仅已配置】注册返上级积分（保存端恒写；字符串输入 → 整数字符串，数字输入 → 整数；默认形态无此键）", example = "5")
		public Object rebate;
	}
}