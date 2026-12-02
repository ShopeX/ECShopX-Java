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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；批量更新注册分销商请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code MembersController.reChangeRegDistributor}（:1317-1347）merged(query+body，body 覆盖)；
 * {@code AdminMemberReChangeRegDistributorService.reChangeRegDistributor}（:75-144）：
 * user_id 必填（缺失/null → 422「会员ID必填」；normalizeUserIds:348+ 柔性：标量 long / JSON 数组 / 数字字符串，正整数去重；
 * 非法 → 422「会员ID不能为空」/「有效的会员ID不能为空」）；distributor_id 必填 long（缺失/null → 422「分销商ID必填」；非 long → 422「分销商ID格式错误」）。
 * 会员查无 → 422「未找到指定的会员信息」；查询 LIMIT 1000（created DESC）。
 * company_id 由 JWT 注入（缺失/非数字 → 401 包装；非请求字段）。双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "MembersReChangeRegDistributorBody",
		description = "批量更新注册分销商请求体（user_id/distributor_id 均必填）")
public class MembersReChangeRegDistributorBodyDoc {

	@Schema(
			description = "会员 ID（必填；柔性：标量 long / JSON 数组 [1,2] / 数字字符串，正整数去重；缺失/null → 422「会员ID必填」；非法 → 422「会员ID不能为空」/「有效的会员ID不能为空」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[1,2,3]")
	public Object user_id;

	@Schema(
			description = "目标分销商/门店 ID（必填 long；缺失/null → 422「分销商ID必填」；非 long → 422「分销商ID格式错误」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Long distributor_id;
}