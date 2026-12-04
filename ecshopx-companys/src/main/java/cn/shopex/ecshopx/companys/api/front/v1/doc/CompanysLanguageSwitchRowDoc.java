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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；已启用语言行（恒 3 键 code/name/sort；仅 enabled 且部署支持的语言，按 FIXED_ORDER：zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU）。
 */
@Schema(name = "CompanysLanguageSwitchRow")
public class CompanysLanguageSwitchRowDoc {

	@Schema(description = "语言码（6 固定枚举）", example = "zh-CN")
	public String code;

	@Schema(description = "显示名", example = "简体中文")
	public String name;

	@Schema(description = "排序（FIXED_ORDER 序号）", example = "0")
	public Integer sort;
}
