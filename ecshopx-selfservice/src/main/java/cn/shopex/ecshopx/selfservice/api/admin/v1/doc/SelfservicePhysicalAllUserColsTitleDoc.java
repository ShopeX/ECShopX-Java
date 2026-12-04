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
 * 仅 OpenAPI 文档；colstitle 元素（恒 2 键；由 form_data 中 key_index 宽松等于 true 的字段汇总，按数组下标去重）。
 */
@Schema(name = "SelfservicePhysicalAllUserColsTitle")
public class SelfservicePhysicalAllUserColsTitleDoc {

	@Schema(description = "字段名（form_data.field_name；对应行内动态键）", example = "height")
	public String prop;

	@Schema(description = "字段标题（form_data.field_title）", example = "身高")
	public String label;
}
