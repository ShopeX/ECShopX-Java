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
 * 仅 OpenAPI 文档；批量变更POS账号状态请求体（{@code @FlexibleBody Map}，**仅 body 通道**）。
 * 证据：{@code PosStoreAccountController.batchStatus} 取 ids(body.get("ids")) 与 str(body,"action") →
 * {@code PosStoreAccountStatusService.batch}（:50-93）。
 * ids：单值或数组（控制器 ids/addId:192-219）；元素 Number &gt;0 或可解析 &gt;0 字符串入选，
 * null/≤0/非数值**静默丢弃**；缺失/空/全无效 → 422「请选择账号」。
 * action：trim 后 enable/disable/resign，其余（含缺失）→ 422「状态无效」（先于 ids 校验）。
 * 其余键忽略。
 */
@Schema(
		name = "CompanysPosAccountBatchStatusBody",
		description = "批量变更POS账号状态请求体（仅 ids/action 两键生效；其余键忽略；仅 body 通道）")
public class CompanysPosAccountBatchStatusBodyDoc {

	@Schema(
			description = "账号 id 集合（**必填**；单值或数组；元素 Number >0 或可解析 >0 字符串，"
					+ "null/≤0/非数值静默丢弃；缺失/空/全无效 → 422 请选择账号）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[1,2,3]")
	public Object ids;

	@Schema(
			description = "状态动作（**必填**；enable 启用 / disable 禁用 / resign 离职；"
					+ "缺失/空白/非法 → 422 状态无效）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			allowableValues = {"enable", "disable", "resign"},
			example = "disable")
	public Object action;
}