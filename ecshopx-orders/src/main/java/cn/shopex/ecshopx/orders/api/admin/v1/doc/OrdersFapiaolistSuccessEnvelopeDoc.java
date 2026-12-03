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
 * 仅 OpenAPI 文档；发票列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(payload)}，
 * OrderController.getInvoiceList）。data 恒 2 键 list/total_count
 * （UserOrderInvoiceAdminGetInvoiceListService.getInvoiceList:120-123）。
 * 行 = **存储 invoice JSON 原样透传**（parseInvoiceJsonForList:164-174，键名运行时决定；空白/解析失败 → {}）
 * + 固定追加 10 键（:86-103）：orderInfo（三态 false/{}/订单详情树）、id/order_id/user_id/status、
 * type_hz 恒「电子发票」、tax_rate 恒「0.13」、user_name 恒「李健」、download_url 恒固定 COS URL（代码硬编码字面量）、
 * amount（元字符串 2 位小数：orderInfo.total_fee 分 /100；fapiaoinfo 为 list/map 时覆写为 Σ price×num）。
 * 存储 invoice JSON 证实键（写入侧 UserOrderInvoiceAdminSetInvoiceService:90-120）：
 * fapiaoinfo/fapiaoinfo_red/fapiaoinfo_query/fapiaoinfo_query_red（开票平台结果透传）+ 客户端发票表单键。
 * 过滤：user_id/id/status 非 0 精确；order_id 非空白非 "0" 精确；id 降序分页。
 * **只读**：SELECT orders_user_invoice + 逐行订单详情构建；无 DB 写/异步/第三方；GET 不触发 @ShopLog。
 * @Activated(routeAlias="invoice.list.get")。
 */
@Schema(name = "OrdersFapiaolistSuccessEnvelope")
public class OrdersFapiaolistSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "发票列表结果（恒 2 键）")
	public OrdersFapiaolistDataDoc data;

	@Schema(name = "OrdersFapiaolistData")
	public static class OrdersFapiaolistDataDoc {

		@Schema(description = "发票行数组（id 降序；行 = 存储 invoice JSON 透传 + 固定追加 10 键；无匹配 → []）")
		public List<OrdersFapiaolistRowDoc> list;

		@Schema(description = "总条数", example = "1")
		public Long total_count;
	}

	/**
	 * 发票行。固定追加键证据：getInvoiceList:86-103；其余键为存储 invoice JSON 原样透传（键名运行时决定，
	 * 证实键 fapiaoinfo/fapiaoinfo_red/fapiaoinfo_query/fapiaoinfo_query_red 及客户端发票表单键；空白/解析失败 → 仅固定键）。
	 */
	@Schema(
			name = "OrdersFapiaolistRow",
			description = "发票行（存储 invoice JSON 透传〔键名运行时决定，证实键 fapiaoinfo 系〕+ 固定追加 10 键）")
	public static class OrdersFapiaolistRowDoc {

		@Schema(
				description = "订单详情（**三态**：false〔order_id 空白/非数字/关联查无〕/ {}〔详情构建含「订单不存在」降级〕/ "
						+ "订单详情对象〔153 键，见 OrdersFapiaolistOrderInfo〕）")
		public OrdersFapiaolistOrderInfoDoc orderInfo;

		@Schema(description = "发票记录自增 ID", example = "1")
		public Long id;

		@Schema(description = "订单号（**字符串**）", example = "202311010001")
		public String order_id;

		@Schema(description = "用户 ID（可 null）", example = "1")
		public Long user_id;

		@Schema(description = "开票状态（0 未开票等；过滤参数 status 同域）", example = "0")
		public Integer status;

		@Schema(description = "发票类型文案（**代码硬编码恒「电子发票」**）", example = "电子发票")
		public String type_hz;

		@Schema(description = "税率（**代码硬编码恒 \"0.13\"**）", example = "0.13")
		public String tax_rate;

		@Schema(description = "用户名（**代码硬编码恒「李健」**）", example = "李健")
		public String user_name;

		@Schema(description = "下载链接（**代码硬编码恒固定 COS URL**）", example = "https://erp-test-1300056727.cos.ap-chengdu.myqcloud.com/pc/JPG/15b9aecdf66b4f4fb40e36784f6eb3db-_MG_9228.JPG")
		public String download_url;

		@Schema(description = "金额（**元字符串 2 位小数**：orderInfo.total_fee 分 /100；fapiaoinfo 为 list/map 时覆写为 Σ price×num）", example = "0.90")
		public String amount;

		@Schema(
				description = "开票结果（存储 invoice JSON 证实键；list/map 时参与 amount 聚合〔元素 price×num〕；键集运行时决定，来自开票平台返回）",
				example = "[{\"price\":0.9,\"num\":1}]")
		public Object fapiaoinfo;
	}
}