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

package cn.shopex.ecshopx.pointsmall.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存基础设置请求体（SettingController.saveSetting:123，JSON CT → query+body 覆盖，否则 body 优先）。
 * **entrance.* 点键折叠进 entrance 对象**（collapseEntranceDotKeys:73-95，dot 键覆盖对象同名键）。仅消费 4 键：
 * freight_type（**必填**；trim 后 cash/point，空白允许〔视为 cash 路径〕；null/其他值 → 422「物流费用必选」）；
 * proportion（**键必须存在且非 null**否则 422「积分商城汇率设置必填」；空白允许；
 * **freight_type=point 且非空白时须 BigDecimal ≥1**否则同文案）；
 * rounding_mode（可选透传存储：up 向上取整/其他向下）；
 * entrance（对象或 entrance.* 点键；mobile_openstatus/pc_openstatus **toString 严格 "true" 才 true**，其余键原样保留）。
 * 其余键忽略（mergedSubset 只取 4 键）。
 */
@Schema(name = "PointsmallSettingSaveBody")
public class PointsmallSettingSaveBodyDoc {

	@Schema(description = "物流费用类型（**必填**；trim 后 cash/point，空白允许；null/其他 → 嵌入 422「物流费用必选」）",
			requiredMode = Schema.RequiredMode.REQUIRED, allowableValues = {"cash", "point"}, example = "cash")
	public Object freight_type;

	@Schema(description = "积分商城汇率（**键必须存在且非 null**否则嵌入 422「积分商城汇率设置必填」；空白允许；"
			+ "freight_type=point 且非空白须数字 ≥1）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
	public Object proportion;

	@Schema(description = "取整模式（可选透传；up 向上取整，其他向下）", example = "down")
	public Object rounding_mode;

	@Schema(description = "入口开关（对象；亦支持 entrance.mobile_openstatus 等**点键折叠**〔dot 键覆盖对象同名键〕；"
			+ "mobile_openstatus/pc_openstatus toString 严格 \"true\" 才 true，其余键原样保留）",
			example = "{\"mobile_openstatus\":\"true\",\"pc_openstatus\":\"false\"}")
	public Object entrance;
}