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
 * 仅 OpenAPI 文档；发票操作成功信封（**标准 ApiResult**，{@code ApiResult.ok(payload)}，
 * OrderController.setInvoice）。data 恒 2 键 list/total_count + **条件键 query_res/red_res**
 * （UserOrderInvoiceAdminSetInvoiceService.setInvoice:126-135）。
 * **GET 触发写操作**：status 为操作类型（非过滤）——2 开票（id 指定行、行 status=1 且无 fapiaoinfo → 航信 createFapiao kptype=1 + 查询）、
 * 5 红冲（id 指定行、行 status=2 → createFapiao kptype=2 + 查询）、8 仅查询（页内全部行 getFapiao）、其余仅列表。
 * 航信 returnCode="0000" → 回写行 status 为请求 status；否则 status 不变（statusIfHangxinOk:162-165）。
 * 行 = 存储 invoice JSON 透传（键名运行时决定）+ 固定 6 键（id/order_id/user_id/status/type_hz 恒空串/amount 恒 "0"）
 * + 条件键 fapiaoinfo/fapiaoinfo_red（createFapiao 结果 4 键）/fapiaoinfo_query/fapiaoinfo_query_red（查询 result，[{c_url}]）。
 * 航信结果（parseOuterResponse:266-294）：returnCode（缺省 "9999"）/returnMessage（缺省 "未知错误"）/result（[{c_url}]）；
 * createFapiao 追加 FPQQLSH（请求流水号，缺省生成 HX{company}_{order}_{millis}）。
 * 副作用：UPDATE orders_user_invoice（invoice JSON + 条件 status）+ 第三方航信 POST XML（DES 加密）+
 * SELECT 发票分页/订单详情/会员信息/发票配置；GET 不触发 @ShopLog。
 * @Activated(routeAlias="invoice.set")。
 */
@Schema(name = "OrdersFapiaosetSuccessEnvelope")
public class OrdersFapiaosetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "发票操作结果（恒 2 键 + 条件键 query_res/red_res）")
	public OrdersFapiaosetDataDoc data;

	@Schema(name = "OrdersFapiaosetData")
	public static class OrdersFapiaosetDataDoc {

		@Schema(description = "发票行数组（id 降序；行 = 存储 invoice JSON 透传 + 固定 6 键 + 条件 fapiaoinfo 系键；无匹配 → []）")
		public List<OrdersFapiaosetRowDoc> list;

		@Schema(description = "总条数", example = "1")
		public Long total_count;

		@Schema(description = "最后一次查询结果（**条件键**：status=5/8 或 status=2 且 id 命中时存在；航信查询结果 3 键）")
		public OrdersFapiaosetHangxinQueryResDoc query_res;

		@Schema(description = "最后一次红冲结果（**条件键**：status=5 且 id 命中行 status=2 时存在；航信开票结果 4 键）")
		public OrdersFapiaosetHangxinCreateResDoc red_res;
	}

	/**
	 * 发票行。固定键证据：setInvoice:72-77；条件键 :90/:103/:118/:120。
	 * 其余键为存储 invoice JSON 原样透传（键名运行时决定；空白 → 仅固定键；解析失败 → 422「发票数据格式错误」）。
	 */
	@Schema(
			name = "OrdersFapiaosetRow",
			description = "发票行（存储 invoice JSON 透传〔键名运行时决定〕+ 固定 6 键 + 条件 fapiaoinfo 系 4 键）")
	public static class OrdersFapiaosetRowDoc {

		@Schema(description = "发票记录自增 ID", example = "1")
		public Long id;

		@Schema(description = "订单号（**字符串**）", example = "202311010001")
		public String order_id;

		@Schema(description = "用户 ID（可 null）", example = "1")
		public Long user_id;

		@Schema(description = "开票状态（航信 returnCode=0000 时回写为请求 status）", example = "1")
		public Integer status;

		@Schema(description = "发票类型文案（**本端点恒空串**，与 fapiaolist 的「电子发票」不同）", example = "")
		public String type_hz;

		@Schema(description = "金额（**本端点恒 \"0\"**，不做聚合）", example = "0")
		public String amount;

		@Schema(description = "开票结果（**条件键**：status=2 开票分支写入；航信开票结果 4 键）")
		public OrdersFapiaosetHangxinCreateResDoc fapiaoinfo;

		@Schema(description = "红冲结果（**条件键**：status=5 红冲分支写入；航信开票结果 4 键）")
		public OrdersFapiaosetHangxinCreateResDoc fapiaoinfo_red;

		@Schema(description = "开票查询结果（**条件键**：kptype=1 查询分支写入；航信 result [{c_url}]）")
		public List<OrdersFapiaosetCUrlDoc> fapiaoinfo_query;

		@Schema(description = "红冲查询结果（**条件键**：kptype=2 查询分支写入；航信 result [{c_url}]）")
		public List<OrdersFapiaosetCUrlDoc> fapiaoinfo_query_red;
	}

	/** 航信查询结果。证据：parseOuterResponse:266-294。 */
	@Schema(name = "OrdersFapiaosetHangxinQueryRes")
	public static class OrdersFapiaosetHangxinQueryResDoc {

		@Schema(description = "航信返回码（\"0000\" 成功；XML 缺失 → \"9999\"）", example = "0000")
		public String returnCode;

		@Schema(description = "航信返回文案（XML 缺失 → \"未知错误\"）", example = "成功")
		public String returnMessage;

		@Schema(description = "发票 PDF 链接数组（returnCode=0000 且加密内容解出 PDF_URL/pdf_url 时 [{c_url}]；否则 []）")
		public List<OrdersFapiaosetCUrlDoc> result;
	}

	/** 航信开票/红冲结果。证据：parseOuterResponse + createFapiao:95。 */
	@Schema(name = "OrdersFapiaosetHangxinCreateRes")
	public static class OrdersFapiaosetHangxinCreateResDoc {

		@Schema(description = "航信返回码（\"0000\" 成功；XML 缺失 → \"9999\"）", example = "0000")
		public String returnCode;

		@Schema(description = "航信返回文案（XML 缺失 → \"未知错误\"）", example = "成功")
		public String returnMessage;

		@Schema(description = "发票 PDF 链接数组（成功且解出 PDF_URL 时 [{c_url}]；否则 []）")
		public List<OrdersFapiaosetCUrlDoc> result;

		@Schema(description = "发票请求流水号（入参 FPQQLSH 或生成 HX{company}_{order}_{millis}）", example = "HX1_202311010001_1700000000000")
		public String FPQQLSH;
	}

	/** PDF 链接行。证据：parseOuterResponse:286-288。 */
	@Schema(name = "OrdersFapiaosetCUrl")
	public static class OrdersFapiaosetCUrlDoc {

		@Schema(description = "发票 PDF 下载链接", example = "https://example.com/fapiao/1.pdf")
		public String c_url;
	}
}