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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；处理佣金提现请求体（BrokerageController.processCashWithdrawal:126）。仅读 2 键：
 * process_type（**必填**；**query 非空白优先，其次 body**〔PopularizeCashWithdrawalProcessParamSupport:29-40〕；
 * 缺失/空白 → Resource「参数错误」；服务层仅 argee〔原文拼写〕/reject，其他 → Resource「参数错误」）；
 * remarks（可选；query 非空白 trim 优先，其次 body remarks toString〔null 保留〕；仅 reject 分支非空白时 trim 写库）。
 */
@Schema(name = "PopularizeCashWithdrawalProcessBody")
public class PopularizeCashWithdrawalProcessBodyDoc {

	@Schema(description = "处理类型（**必填**；query 非空白优先于 body；仅 argee〔同意，原文拼写〕/reject〔拒绝〕；缺失/其他 → 嵌入 422「参数错误」）",
			requiredMode = Schema.RequiredMode.REQUIRED, allowableValues = {"argee", "reject"}, example = "argee")
	public Object process_type;

	@Schema(description = "备注（可选；query 非空白 trim 优先于 body；仅 reject 分支非空白时 trim 写 remarks 列）",
			example = "资料不全")
	public Object remarks;
}