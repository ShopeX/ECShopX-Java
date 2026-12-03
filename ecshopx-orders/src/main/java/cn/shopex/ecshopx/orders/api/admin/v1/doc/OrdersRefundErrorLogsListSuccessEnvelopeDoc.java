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
 * 仅 OpenAPI 文档；退款错误列表成功信封（**标准 ApiResult**，RefundErrorLogsController.getList:55）。
 * data 恒 2 键 total_count（Long）/list（RefundErrorLogsService.getList:74-149）。
 * 过滤：JWT company_id（null/空白 → IS NULL；数字 eq；非数字字符串原样 eq）
 * + operator_type=merchant → merchant_id=JWT merchant_id；supplier → supplier_id=JWT operator_id（同宽松规则，忽略大小写）。
 * distributor_id：query 原文（非空白且非 "0"）——JWT distributor_ids 集合空 → 原样 eq；
 * 集合非空 → query 须宽松命中集合（字符串等或 parseLong 等）才 eq，不命中**不加过滤**；query 缺失且集合非空 → IN 集合。
 * status：waiting → is_resubmit=false；is_resubmit → true；其他忽略。
 * order_id：trim 非空白且非 "0" → 原样 eq。start_time+end_time：**须同时提供且均非空白非 "0"** → create_time ≥/≤（原文比较）。
 * page 缺省 1（<1 归 1）；pageSize 缺省 20（parseInt 原样，无 <1 归一、无上限）。排序 id DESC。
 * 行恒 14 键（RefundErrorLogsRowResponseSupport.row；RefundErrorLogs 域类型；data_json 存储 JSON 字符串原样不解码）。
 * 副作用：无（只读）；GET 不触发 @ShopLog。@Activated(routeAlias="trade.refunderrorlogs.list")。
 */
@Schema(name = "OrdersRefundErrorLogsListSuccessEnvelope")
public class OrdersRefundErrorLogsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public OrdersRefundErrorLogsListDataDoc data;

	@Schema(name = "OrdersRefundErrorLogsListData")
	public static class OrdersRefundErrorLogsListDataDoc {

		@Schema(description = "总条数（Long）", example = "1")
		public Long total_count;

		@Schema(description = "退款错误行数组（每行恒 14 键；无数据 []）")
		public List<OrdersRefundErrorLogsRowDoc> list;
	}

	/** 退款错误行。证据：RefundErrorLogsRowResponseSupport.row + RefundErrorLogs 域。 */
	@Schema(name = "OrdersRefundErrorLogsRow", description = "退款错误行（恒 14 键）")
	public static class OrdersRefundErrorLogsRowDoc {

		@Schema(description = "日志 ID", example = "1")
		public Long id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "订单号（Long）", example = "202311010001")
		public Long order_id;

		@Schema(description = "供应商 ID（缺省 0）", example = "0")
		public Long supplier_id;

		@Schema(description = "小程序 appid（可 null）", example = "wx1234567890")
		public String wxa_appid;

		@Schema(description = "退款请求数据（**存储 JSON 字符串原样，不解码**；含 refund_bn/company_id 等，重提时解析）",
				example = "{\"refund_bn\":1,\"company_id\":1}")
		public String data_json;

		@Schema(description = "状态（存储字符串原样，可 null）", example = "FAIL")
		public String status;

		@Schema(description = "渠道错误码（可 null）", example = "REFUND_FAIL")
		public String error_code;

		@Schema(description = "渠道错误描述（可 null）", example = "余额不足")
		public String error_desc;

		@Schema(description = "是否已重提（Boolean；缺省 false）", example = "false")
		public Boolean is_resubmit;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer create_time;

		@Schema(description = "更新时间（Unix 秒；可 null）", example = "1700000000")
		public Integer update_time;

		@Schema(description = "商户 ID（缺省 0）", example = "0")
		public Long merchant_id;

		@Schema(description = "店铺 ID（缺省 0）", example = "0")
		public Long distributor_id;
	}
}