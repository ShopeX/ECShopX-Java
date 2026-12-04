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
 * 仅 OpenAPI 文档；更新门店人员请求体（@FlexibleBody(required=false) Map；query 同名键合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖。**shop_id 与 distributor_id 互斥**；name/mobile/至少一类 ID 必填（与创建同批校验）。
 * JWT shop_ids/distributor_ids 范围越界 → 嵌入 403。**定位含 salesperson_type**（类型不匹配 → 更新的人员不存在）。
 */
@Schema(name = "SalespersonShopsUpdateBody")
public class SalespersonShopsUpdateBodyDoc {

	@Schema(description = "姓名（**必填非空**（trim，加密更新）；缺失 → 422「请填写必填信息」）", example = "王五", requiredMode = Schema.RequiredMode.REQUIRED)
	public String name;

	@Schema(description = "手机号（**必填非空**（trim，加密更新）；同类型他人占用 → 422「当前手机号已经已绑定为管理员/核销员」（原文叠字））",
			example = "13700137000", requiredMode = Schema.RequiredMode.REQUIRED)
	public String mobile;

	@Schema(description = "人员类型（可选；空白 → admin；**参与定位条件**——与库内类型不符 → 422「更新的人员不存在」）", example = "admin")
	public String salesperson_type;

	@Schema(description = "微信门店 ID 列表（可多值；**与 distributor_id 互斥**；非数字 → 422「shop_id 格式错误」；"
			+ "JWT 越界 → 嵌入 403「门店权限不足」；非空 → 关联全删重建 store_type=shop；**主表 shop_id 不更新**）",
			example = "[101]")
	public Object shop_id;

	@Schema(description = "店铺 ID 列表（可多值；**与 shop_id 互斥**；非数字 → 422「distributor_id 格式错误」；"
			+ "JWT 越界 → 嵌入 403「店铺权限不足」；非空 → 关联全删重建 store_type=distributor）",
			example = "[5,6]")
	public Object distributor_id;
}
