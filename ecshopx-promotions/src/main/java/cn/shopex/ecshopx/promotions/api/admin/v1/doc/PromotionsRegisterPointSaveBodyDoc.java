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
 * 仅 OpenAPI 文档；保存注册积分请求体（POST /point，@FlexibleBody Map；query 同名键等价合并，body 覆盖 query）。
 * 证据 RegisterPointConfigService.saveRegisterPointConfig：payload 仅收 is_open/type/point/rebate 四键
 * （is_open/type **键存在才写且原值透传**；point/rebate **必填整数形态**并归一后恒写）。
 * 整数形态：字符串须 ^(-?)(0|[1-9]\d*)$（保留字符串）；数字须无小数位（转 long）；bool/null/空白/小数 → 各自 422。
 */
@Schema(name = "PromotionsRegisterPointSaveBody")
public class PromotionsRegisterPointSaveBodyDoc {

	@Schema(description = "注册赠送积分（**必填整数形态**：整数字符串（保留字符串存储）或无小数位数字（转 long）；"
			+ "null/bool/空白/小数/非法 → 422「注册赠送积分必须为整数」；**允许负数与 0**）",
			example = "10", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object point;

	@Schema(description = "注册返上级积分（**必填整数形态**，校验同 point；违规 → 422「注册返上级积分必须为整数」）",
			example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object rebate;

	@Schema(description = "开关（可选；**键存在才写入且原值透传不归一**（bool/字符串/数字均可）；缺省则存储无此键）", example = "true")
	public Object is_open;

	@Schema(description = "配置类型（可选；键存在且非 null → toString 拼 Redis 键 registerPoint:{companyId}:{type} 并透传存储；缺省键用空串；不校验枚举）",
			example = "point")
	public Object type;
}