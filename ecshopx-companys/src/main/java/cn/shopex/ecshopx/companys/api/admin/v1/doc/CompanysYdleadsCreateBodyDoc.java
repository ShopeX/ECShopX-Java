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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；云店留资创建请求体（{@code @FlexibleBody Map}，query 首个非空白值 + body 覆盖）。
 * 证据：{@code OperatorsController.createYdleads}（:1592-1627）：仅读
 * goods_name/call_name/sex/mobile 四键（stringVal：toString trim，null/空白 → null → 422），
 * 其余键忽略。四键均必填：订购套餐必填 / 称呼必填 / 性别必填 / 手机号码必填。
 */
@Schema(
		name = "CompanysYdleadsCreateBody",
		description = "云店留资创建请求体（仅 4 键生效，均必填非空白；其余键忽略；query 与 body 同名键 body 优先）")
public class CompanysYdleadsCreateBodyDoc {

	@Schema(description = "订购套餐（**必填**；toString trim，null/空白 → 422 订购套餐必填）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "云店标准版")
	public Object goods_name;

	@Schema(description = "称呼（**必填**；toString trim，null/空白 → 422 称呼必填）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "张先生")
	public Object call_name;

	@Schema(description = "性别（**必填**；toString trim，null/空白 → 422 性别必填；值原样透传 Prism）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "男")
	public Object sex;

	@Schema(description = "手机号码（**必填**；toString trim，null/空白 → 422 手机号码必填；无格式校验）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "13800138000")
	public Object mobile;
}