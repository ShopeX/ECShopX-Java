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
 * 仅 OpenAPI 文档；订单配置设置请求体（OrderController.setOrderSetting:1812-1822，merged=query/form+body，body 覆盖）。
 * 7 键**全部可选**（AdminOrderValiditySettingSetService.setOrderSetting:54-97，缺失归默认后**整体覆写** Redis，非增量补丁）。
 * order_cancel_time 宽松 parseInt 缺省 15（**<5 → 422「订单自动取消时间需大于等于5分钟」**）；
 * order_finish_time 缺失/null/空白串 → 7，否则**原值透传存储**（可字符串）；
 * latest_aftersale_time/auto_refuse_time/is_refund_freight 宽松 parseInt 缺省 0；
 * auto_aftersales 宽松真值（false/0/\"0\"/\"false\"/空串 → false，其余 → true；开启需 ERP 校验）；
 * offline_aftersales **仅 true/\"true\"** → true；is_refund_freight 宽松 ==1 时发布自动退运费事件。
 */
@Schema(name = "OrdersSettingSetBody")
public class OrdersSettingSetBodyDoc {

	@Schema(description = "订单自动取消时间（**分钟**；可选，宽松 parseInt 缺省 15；**<5 → 422「订单自动取消时间需大于等于5分钟」**）", example = "15")
	public Object order_cancel_time;

	@Schema(description = "订单自动完成时间（天；可选，缺失/null/空白串 → 7；否则原值透传存储，可字符串）", example = "7")
	public Object order_finish_time;

	@Schema(description = "最晚售后时间（天；可选，宽松 parseInt 缺省 0=不限制）", example = "0")
	public Object latest_aftersale_time;

	@Schema(description = "自动拒绝退款时间（天；可选，宽松 parseInt 缺省 0=关闭）", example = "0")
	public Object auto_refuse_time;

	@Schema(
			description = "自动审批同意售后（可选；宽松真值：false/0/\"0\"/\"false\"/空串 → false，其余 → true；"
					+ "**开启时聚水潭/旺店通 ERP 已开启且存在待审核取消申请 → 422「有未审核的取消订单申请，不能开启自动审批同意」**）",
			example = "false")
	public Object auto_aftersales;

	@Schema(description = "线下售后开关（可选；**仅布尔 true 或字符串 \"true\"** 开启，其余含 \"1\" → false）", example = "false")
	public Object offline_aftersales;

	@Schema(description = "退款是否退运费（0/1；可选，宽松 parseInt 缺省 0；**入参宽松 ==1 时发布自动退运费事件**）", example = "0")
	public Object is_refund_freight;

	@Schema(description = "后生成订单开关（0 先生成订单，1 支付成功后再生成；缺省 0）", example = "0")
	public Object create_order_after_pay;

	@Schema(description = "开启审单（0/1；缺省 0）", example = "0")
	public Object order_audit_enabled;

	@Schema(description = "订单自动审批通过（0/1；缺省 0；为 1 时必须至少有一个时间点）", example = "0")
	public Object order_auto_audit_enabled;

	@Schema(description = "每日自动审单时间点，元素为 HH:mm:ss", example = "[\"09:00:00\"]")
	public Object order_auto_audit_times;
}