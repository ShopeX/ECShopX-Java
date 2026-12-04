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
 * 仅 OpenAPI 文档；options 数组元素（写入侧 FormSettingOptionItem：value/image_url）。
 * 读取为 DB JSON 解析（textual → 字符串；空数组/非法/null → null；历史其他形态透传）。
 */
@Schema(name = "SelfserviceFormSettingOptionItem")
public class SelfserviceFormSettingOptionItemDoc {

	@Schema(description = "选项值", example = "选项A")
	public String value;

	@Schema(description = "选项图 URL（可 null）", example = "null")
	public String image_url;
}
