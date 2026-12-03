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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；处方单处理请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code OrderController.processDrugOrders}（:1232-1252）：merged = query/form 参数先入，
 * JSON body 后入（**同名键 body 覆盖 query/form**），再覆写 order_id 为 path 值。
 * 服务读取键（AdminProcessDrugOrdersService.processDrugOrders:56-95）：
 * status（isApproveStatus:124-142 缺失/null → 同意；Boolean 原值；字符串 trim 忽略大小写 "true" → 同意；
 * 数字/其他 → 拒绝）；receipt_type（approveDrugPickup:154 firstString 缺省 ziti；忽略大小写 ziti → 写自提门店）；
 * shop_id（同意且 ziti 时必填，isZitiShopIdTruthy:262-277 + Long.parseLong 非 0，否则 422「请选择自提门店」）；
 * reject_reason（rejectDrugPickup:224-226 可选，trim 缺省 ""，写入取消单 cancel_reason）；
 * other_reason（拒绝整单已付分支兜底原因，AdminNormalOrderFullCancelService:259-266；reject_reason 与 other_reason 均空 → 422「取消原因必选，」）。
 * 拒绝路径 mergedCopy 覆写 cancel_reason/cancel_from=shop；company_id/user_id/mobile 缺省由 JWT/assoc 注入
 * （putIfAbsent，用户同名键仅透传流程日志，不影响业务取值）。
 */
@Schema(
		name = "OrdersProcessDrugBody",
		description = "处方单处理请求体（status 缺省同意；同意且 receipt_type=ziti（缺省）时 shop_id 必填；可改经 query/form 传递，JSON body 同名键覆盖 query/form）")
public class OrdersProcessDrugBodyDoc {

	@Schema(
			description = "审核动作（可选；缺失/null → 同意；布尔 true/false 原值；字符串 trim 忽略大小写 \"true\" → 同意，"
					+ "\"false\"/数字/其他值 → 拒绝（拒绝走取消订单链路））",
			example = "true")
	public Object status;

	@Schema(
			description = "收货方式（可选；缺省 ziti。忽略大小写 ziti → 同意时写入自提门店（shop_id 必填）；"
					+ "其他值 → 仅置 ziti_status=APPROVE，不改 receipt_type/shop_id）",
			example = "ziti")
	public Object receipt_type;

	@Schema(
			description = "自提门店 ID（同意且 receipt_type=ziti（含缺省）时必填；truthy 且 Long.parseLong 非 0，"
					+ "null/false/0/\"0\"/空白/非数字 → 422「请选择自提门店」；写入主单/关联单/供应商子单 shop_id）",
			example = "1")
	public Object shop_id;

	@Schema(
			description = "拒绝原因（可选；拒绝分支 trim 后写入取消单 cancel_reason；拒绝且订单已付时与 other_reason 均空 → 422「取消原因必选，」）",
			example = "处方审核不通过")
	public Object reject_reason;

	@Schema(
			description = "其他原因文案（可选；拒绝整单已付分支兜底原因校验，随流程日志 params 透传）",
			example = "处方信息有误")
	public Object other_reason;
}