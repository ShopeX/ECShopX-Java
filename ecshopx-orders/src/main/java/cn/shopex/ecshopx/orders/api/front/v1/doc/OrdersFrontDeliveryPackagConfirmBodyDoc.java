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
 * 仅 OpenAPI 文档；H5 打包确认请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**；
 * JSON / form-urlencoded / multipart 三通道等价；显式 @RequestParam order_id 与 FlexibleParameterMap 双读，
 * merged 中 body 值优先）。
 * 证据：WxappOrderController.confirmDeliveryPackag → resolveOrderIdForCancelDeliveryStaff（键缺失/null/空白 →
 * 嵌入 422 订单号必填）→ WxappFrontSelfDeliveryMutationService.confirmDeliveryPackag（非 Long/≤0 → 422 订单号缺少！）→
 * AccessGuard（merchant 收件 + 自配送员归属店铺校验，违规 → **嵌入 403 无权操作该单据**）→
 * AdminConfirmDeliveryPackagService（@Transactional 回写 self_delivery_status=PACKAGED）。
 * company_id/user_id 取自 JWT claims；operator_type=""/operator_id=0（日志记 system）。仅读取 order_id 一键。
 */
@Schema(name = "OrdersFrontDeliveryPackagConfirmBody", description = "打包确认入参（query/body 等价合并，body 优先；仅 order_id 键）")
public class OrdersFrontDeliveryPackagConfirmBodyDoc {

	@Schema(description = "订单号（**必填**；键缺失/null/空白 → 嵌入 422 订单号必填；非 Long/≤0 → 422 订单号缺少！）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "202612070001")
	public Object order_id;
}