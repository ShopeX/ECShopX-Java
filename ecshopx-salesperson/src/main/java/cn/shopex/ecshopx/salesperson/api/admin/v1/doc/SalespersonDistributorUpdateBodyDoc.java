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


package cn.shopex.ecshopx.salesperson.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新店铺导购员请求体（@FlexibleBody(required=false) Map；query/form 同名键合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖。全部字段可选——空白/缺省不更新对应列（**role 解析为 0 也视为不更新**）。
 */
@Schema(name = "SalespersonDistributorUpdateBody")
public class SalespersonDistributorUpdateBodyDoc {

	@Schema(description = "手机号（可选；非空白才更新（加密存储）；**同店其他导购员已用 → 422「当前手机号已经已绑定」**（原文如此）；不校验会员存在）",
			example = "13900139000")
	public String mobile;

	@Schema(description = "导购员姓名（可选；非空白才更新（加密存储））", example = "李四")
	public String salesman_name;

	@Schema(description = "有效标记（可选；非空白才更新，**原样字符串落库**（如 true/false））", example = "false")
	public String is_valid;

	@Schema(description = "角色（可选；宽松取前导数字；**解析为 0/缺省 → 不更新**；非 0 才写 role 字符串）", example = "2")
	public Object role;

	@Schema(description = "关联店铺 ID 列表（可选；query 重复参数与 body 数组/标量合并去重（LinkedHashSet）；非数字 → 422「distributor_id 格式错误」；"
			+ "**非空 → 全删旧关联重建（store_type=distributor）**；空/缺省不动关联；不校验店铺存在）",
			example = "[5,6]")
	public Object distributor_id;
}
