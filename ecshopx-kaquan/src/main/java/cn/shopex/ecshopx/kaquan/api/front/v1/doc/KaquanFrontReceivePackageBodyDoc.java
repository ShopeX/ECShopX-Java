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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 领取券包入参（front UserDiscountController.receivesPackage，@FlexibleBody）。
 * 证据：mergeReceiveCardPackageInput——Content-Type 含 application/json → query 铺底、body 同名覆盖；非 JSON 仅 body（form）。
 * package_id 必填（键缺失/null/空白串 → Resource「 卡券包ID必填」，**文案带前导空格**；宽松 Long ≤0 → BadRequest「卡券包ID必须为大于0的整数」嵌入 400）。
 * sales_person_id 优先（非 null 时），否则 salesperson_id；宽松 Long 缺省 0（导购任务归属）。
 */
@Schema(name = "KaquanFrontReceivePackageBody", description = "领取券包入参（package_id 必填 + 导购别名键）")
public class KaquanFrontReceivePackageBodyDoc {

	@Schema(description = "券包 ID（必填正整数；缺失/null/空白 → 嵌入 422 卡券包ID必填；≤0/非整数 → 嵌入 400 卡券包ID必须为大于0的整数）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "5")
	public Long package_id;

	@Schema(description = "导购 ID（优先键；宽松 Long 缺省 0）", example = "0")
	public Long sales_person_id;

	@Schema(description = "导购 ID 别名（sales_person_id 缺失/null 时读取）", example = "0")
	public Long salesperson_id;
}