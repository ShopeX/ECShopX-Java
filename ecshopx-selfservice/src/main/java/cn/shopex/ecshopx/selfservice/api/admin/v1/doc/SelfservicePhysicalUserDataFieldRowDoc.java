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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；体测字段聚合行（list/keyindex 元素，3 固定键 + 2 条件键）。
 * fieldvalue 按记录序（record_date DESC,id DESC）稠密 Double 数组（**缺记录位为 null**，非法数值归 0.0）；
 * thisweek=第 1 条值、lastweek=第 2 条值（存在才出现）。
 */
@Schema(name = "SelfservicePhysicalUserDataFieldRow")
public class SelfservicePhysicalUserDataFieldRowDoc {

	@Schema(description = "字段标题（form_data.field_title）", example = "身高")
	public String fieldname;

	@Schema(description = "字段名（form_data.field_name）", example = "height")
	public String fieldkey;

	@Schema(description = "各次记录值数组（Double；缺位 null；非法数值 0.0；最新在前）", example = "[175.0,174.0]")
	public java.util.List<Double> fieldvalue;

	@Schema(description = "【条件键：有第 1 条记录】最近一次值", example = "175.0")
	public Double thisweek;

	@Schema(description = "【条件键：有第 2 条记录】上一次值", example = "174.0")
	public Double lastweek;
}
