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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；设置默认门店请求体（{@code @FlexibleBody Map}，DistributorController:1800-1850）。
 * 控制器仅读取 distributor_id（{@code merged.get("distributor_id")}，接受数字或数字字符串）：
 * 缺失/null/空白/解析后 ≤0 → HTTP 200 {data:{message:店铺必选！,status_code:411}}；
 * 非数值字符串/非数字类型 → HTTP 200 {data:{message:distributor_id=X的店铺不存在,status_code:422}}。
 * operator_type/company_id/merchant_id/distributorIds 由 JWT/激活中间件注入 merged，非用户请求体字段。
 * 双通道：mergeInputLikeFlexibleResolver 合并请求参数（query/form）与 body。
 */
@Schema(name = "DistributionDefaultSetBody")
public class DistributionDefaultSetBodyDoc {

	@Schema(
			description = "店铺（分销员）ID（必填，接受数字或数字字符串；缺失/空白/≤0 → 411「店铺必选！」；非数值 → 422「distributor_id=X的店铺不存在」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Integer distributor_id;
}