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
import java.util.List;

/**
 * 仅 OpenAPI 文档；物流详情成功信封（**标准 ApiResult**，{@code ApiResult.ok(traces)}，
 * OrderController.trackerpull）。data 为轨迹数组，元素恒 2 键 AcceptTime/AcceptStation（均字符串）：
 * kdniao 分支（KdniaoTrackQueryService.parseTraces:154-181）：Traces 归一 AcceptTime + AcceptStation
 * （HTML 标签剥离 trim，AcceptStation 空白回退 Station），**按 AcceptTime 字符串降序**；Traces 缺失/非数组 → []。
 * kuaidi100 分支（Kuaidi100TrackQueryService.queryTraces:116-132）：data 数组 ftime/context 归一同 2 键
 * （HTML 剥离 trim），保持 API 顺序；data 缺失/非数组 → []。
 * 副作用：第三方快递鸟/快递100 API + Redis 配置读 + SELECT orders_delivery/logistics（**无 DB 写**）；
 * GET 不触发 @ShopLog。全部业务失败为无嵌入码 BadRequest/ResourceException → HTTP 200 嵌入 422。
 * @Activated(routeAlias="order.delivery.details")。
 */
@Schema(name = "OrdersDeliveryDetailsSuccessEnvelope")
public class OrdersDeliveryDetailsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "物流轨迹数组（元素恒 2 键；无轨迹 → []；kdniao 按 AcceptTime 降序，kuaidi100 保持 API 顺序）")
	public List<OrdersDeliveryDetailsTraceRowDoc> data;

	/** 轨迹行。证据：KdniaoTrackQueryService.parseTraces:175-178 / Kuaidi100TrackQueryService.queryTraces:127-130。 */
	@Schema(name = "OrdersDeliveryDetailsTraceRow")
	public static class OrdersDeliveryDetailsTraceRowDoc {

		@Schema(description = "轨迹时间（字符串；kdniao AcceptTime / kuaidi100 ftime；缺失 → 空串）", example = "2023-11-14 22:13:20")
		public String AcceptTime;

		@Schema(description = "轨迹描述（HTML 标签剥离 trim；kdniao AcceptStation 回退 Station / kuaidi100 context；缺失 → 空串）", example = "快件已签收")
		public String AcceptStation;
	}
}