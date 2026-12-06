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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 更新自配送请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**；
 * JSON / form-urlencoded / multipart 三通道等价）。
 * 证据：WxappOrderController.updateDelivery → requireDeliveryCorpAndCodeForUpdate（delivery_corp/delivery_code
 * 两键必填，缺失 → 嵌入 422 物流公司编码必填/物流公司快递号必填，**先于门禁**）→
 * WxappFrontSelfDeliveryMutationService.updateDelivery（AccessGuard.assertAuthorizedForDeliveryId：
 * 发货单查无 → 422 发货单不存在；订单非 merchant/非归属配送员 → **嵌入 403 无权操作该单据**）→
 * AdminOrderUpdateDeliveryService.updateDelivery（与后台共用；**门禁只放行 merchant 单 → 实际仅 merchant 分支可达**，
 * courier 分支代码存在但本入口不可达）。
 * 读取 6 用户键（语义与后台 OrdersDeliveryUpdateBody 一致，本类覆写 front 错误面）：
 * self_delivery_status（merchant 必填，枚举大小写敏感，失败 → **嵌入 400**）、self_delivery_operator_id（可选，
 * 非法 → 400 配送员标识无效；费用计费失败 → 422）、delivery_remark/delivery_pics（可选，仅流程日志）。
 * orders_delivery_id 由 path 注入；company_id/operator_type=admin 由控制器覆写、operator_id=claims.user_id。
 */
@Schema(
		name = "OrdersFrontUpdateDeliveryBody",
		description = "更新自配送入参（delivery_corp/delivery_code/self_delivery_status 必填；仅 merchant 自配单可达；query/body 等价合并，body 优先）")
public class OrdersFrontUpdateDeliveryBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "快递公司编码（**必填**；null/空白 → 嵌入 422 物流公司编码必填；merchant 分支仅入流程日志，不改发货单）",
			example = "SF")
	public Object delivery_corp;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "物流单号（**必填**；null/空白 → 嵌入 422 物流公司快递号必填；merchant 分支仅入流程日志，不改发货单）",
			example = "SF1234567890")
	public Object delivery_code;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "自配送状态（**必填**；缺失/空白 → **嵌入 400** 自配送状态必填；枚举 PACKAGED 已打包 / DELIVERING 配送中 / "
					+ "DONE 商品已送达 / CONFIRMING 取消配送，**大小写敏感**，其余 → 400 自配送状态无效；"
					+ "CONFIRMING 清零配送员与费用；DONE 写 self_delivery_end_time）",
			allowableValues = {"PACKAGED", "DELIVERING", "DONE", "CONFIRMING"},
			example = "DELIVERING")
	public Object self_delivery_status;

	@Schema(
			description = "自配送员 ID（可选；null/空白 → 0；字符串非数字/其他类型 → **嵌入 400** 配送员标识无效；"
					+ "订单 self_delivery_fee=0 且本值 >0 时按配送员结算方式计费并回写：查无员工 → 422 选择的配送员不存在，请确认；"
					+ "结算方式非 order/amount → 422 配送员结算方式无效；amount 方式 total_fee 非数字 → 422 订单不存在）",
			example = "1")
	public Object self_delivery_operator_id;

	@Schema(description = "配送备注（可选；写入流程日志 delivery_remark）", example = "已打包")
	public Object delivery_remark;

	@Schema(description = "配送图片（可选；写入流程日志 pics）", example = "[\"https://example.com/delivery/1.jpg\"]")
	public Object delivery_pics;
}