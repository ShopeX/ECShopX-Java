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
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 发货单物流成功信封（标准 ApiResult，front DeliveryController.deliveryInfo）。
 * 证据：WxappDeliveryInfoService.deliveryInfo —— data=轨迹行数组（恒 2 键 AcceptTime/AcceptStation，
 * AcceptTime 降序）。轨迹来源三分支：顺丰 BSP（delivery_corp=SF 且 sfbsp 配置开启）→
 * kuaidi100（delivery_corp_source=kuaidi100）→ 快递鸟。
 * **占位形态**：delivery_id 非数字 / 发货单不存在 / user_id 与单据不符 / 第三方异常 →
 * 单行 [{AcceptTime:当前时间 yyyy-MM-dd HH:mm:ss, AcceptStation:"暂无物流信息"}]。
 * 只读 + 第三方物流查询；参数缺失 → 嵌入 400 缺少发货单id。
 */
@Schema(name = "OrdersFrontDeliveryTrackerSuccessEnvelope")
public class OrdersFrontDeliveryTrackerSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "轨迹行数组（AcceptTime 降序；异常/未命中 → 单行「暂无物流信息」占位）")
	public List<OrdersFrontDeliveryTraceRowDoc> data;

	@Schema(name = "OrdersFrontDeliveryTraceRow", description = "物流轨迹行（恒 2 键；三来源同构）")
	public static class OrdersFrontDeliveryTraceRowDoc {

		@Schema(description = "轨迹时间（yyyy-MM-dd HH:mm:ss；占位行=当前时间）", example = "2026-12-06 10:00:00")
		public String AcceptTime;

		@Schema(description = "轨迹描述（去 HTML 标签；顺丰 BSP=地址-备注；占位行「暂无物流信息」）", example = "快件已揽收")
		public String AcceptStation;
	}
}