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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；extra_data 元素（恒 2 项固定：楼号/房号）。
 */
@Schema(name = "CommunityActivityDetailExtraField")
public class CommunityActivityDetailExtraFieldDoc {

	@Schema(description = "字段名（楼号/房号）", example = "楼号")
	public String field_name;

	@Schema(description = "恒 text", example = "text")
	public String field_type;

	@Schema(description = "恒 false", example = "false")
	public Boolean is_numeric;

	@Schema(description = "单位（楼/栋 或 号/室）", example = "楼/栋")
	public String unit;
}
