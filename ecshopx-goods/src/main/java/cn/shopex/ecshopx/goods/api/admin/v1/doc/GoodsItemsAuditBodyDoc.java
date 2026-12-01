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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；商品审核请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ItemsController.auditItems}：mergeInputLikeFlexibleResolver（JSON 时 query/form + body，body 覆盖；
 * 非 JSON 取 form 映射）；operator_type 由 JWT 注入覆盖；company_id/operator_id 经 readRequiredLong
 * （缺失/非数字 → BadRequest「company_id 缺失或无效」/「operator_id 缺失或无效」，无 DingoResponse → 真实 400）。
 * {@code ItemsAuditUpdateService.auditItems}：audit_status/audit_reason 原样写入（可 null）；
 * goods_id 四分支（parseGoodsIdClause）：null/空白 → WHERE goods_id IS NULL；数字/数字串 → 单商品；
 * 非空数组 → IN 批量；**空数组 → 无 goods_id 条件（本公司全部商品）**；非数字串 → NumberFormatException → 真实 500。
 * audit_status 库值枚举（Items 实体注释）：submitting 待提交/approved 成功/processing 审核中/rejected 审核拒绝（代码不校验，原样写入）。
 * 前置 gate（validateBeforeAudit）：operator_type 空白 → 400「operator_type 不能为空」；审核路由权限/激活/店铺校验
 * → ForbiddenException（真实 403）：未激活/未激活或者被禁止登入/权限信息有误/您没有权限管理此店铺/您没有此操作的权限/帐号没有绑定角色，请联系管理员添加。
 */
@Schema(
		name = "GoodsItemsAuditBody",
		description = "商品审核请求体（audit_status/audit_reason/goods_id 均可选；goods_id 缺省语义见字段说明）")
public class GoodsItemsAuditBodyDoc {

	@Schema(
			description = "审核状态（可选；原样写入不校验；库值枚举：submitting 待提交 / approved 成功 / processing 审核中 / rejected 审核拒绝；null 亦写入）",
			allowableValues = {"submitting", "approved", "processing", "rejected"},
			example = "approved")
	public String audit_status;

	@Schema(description = "审核原因/备注（可选；原样写入，可 null）", example = "资料齐全")
	public String audit_reason;

	@Schema(
			description = "商品 ID（可选，多形态：数字/数字串 → 单商品；非空数组 → 批量 IN；**null/空白 → 仅更新 goods_id IS NULL 的行；"
					+ "空数组 → 本公司全部商品（无 goods_id 条件，慎用）**；非数字串 → 真实 500）",
			example = "1001")
	public Object goods_id;
}