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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 用户评价请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**；
 * JSON / form-urlencoded / multipart 三通道等价）。
 * 证据：WxappOrderController（WxappTradeRateController.addRate）→ WxappTradeRateAddRateService.addRate:54-90 →
 * WxappTradeRateAddRateTxService.addRateInternal。
 * 读取 3 用户键：order_id（必填；空白 → 400 order_id 必填；非 Long → 400 order_id 格式错误；查无 → 422 订单不存在）、
 * anonymous（可选宽松布尔：Boolean/非 0 数字/"true"/"1"，缺省 false）、
 * rates（必填；数组 / 对象数组 / **数字键 Map（form 通道 rates[0][item_id] 展开，键须纯数字，按数值排序）**；
 * 空 → 400 rates 不能为空；非上述形态/元素非对象 → 400 rates 格式错误）。
 * rates 元素读 4 键（见 OrdersFrontRateCreateLine）。
 * company_id/user_id/unionid 取自 JWT claims（ids≤0 → 真实 401）。
 * 参数校验失败 BadRequestException → **嵌入 400**；业务失败 ResourceException → 嵌入 422（HTTP 均 200）。
 */
@Schema(name = "OrdersFrontRateCreateBody", description = "用户评价入参（order_id/rates 必填；anonymous 可选；query/body 等价合并，body 优先）")
public class OrdersFrontRateCreateBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "订单号（**必填**；缺失/空白 → 嵌入 400 order_id 必填；非 Long → 400 order_id 格式错误；查无 → 嵌入 422 订单不存在）",
			example = "202612070001")
	public Object order_id;

	@Schema(
			description = "是否匿名评价（可选；宽松布尔：Boolean/非 0 数字/\"true\"（忽略大小写）/\"1\" → true；缺省 false）",
			example = "false")
	public Object anonymous;

	@ArraySchema(
			schema = @Schema(implementation = OrdersFrontRateCreateLineDoc.class),
			arraySchema = @Schema(
					requiredMode = Schema.RequiredMode.REQUIRED,
					description = "评价行集合（**必填**；JSON 数组或数字键 Map（form 通道 rates[0][item_id] 展开，键纯数字按数值排序）；"
							+ "null/空 → 400 rates 不能为空；其他形态/元素非对象/Map 键非数字 → 400 rates 格式错误；"
							+ "同单同 item 已有评价的行静默跳过；全部跳过 → data={status:0}"))
	public List<OrdersFrontRateCreateLineDoc> rates;

	/** rates 元素。证据：WxappTradeRateAddRateService.parseRateLine:159-176。 */
	@Schema(name = "OrdersFrontRateCreateLine", description = "评价行（item_id/content/star 必填；pics 可选）")
	public static class OrdersFrontRateCreateLineDoc {

		@Schema(
				requiredMode = Schema.RequiredMode.REQUIRED,
				description = "商品 item ID（**必填**；缺失/非 Long → 400 item_id 无效；<1 → 400 item_id 无效；"
						+ "商品行查无（pointsmall 单查积分商城表）→ 422 商品不存在）",
				example = "1001")
		public Object item_id;

		@Schema(
				requiredMode = Schema.RequiredMode.REQUIRED,
				description = "评价内容（**必填**；缺失/空白 → 400 content 不能为空；trim 后存储，content_len=UTF-8 字节数）",
				example = "质量很好，物流快")
		public Object content;

		@Schema(
				requiredMode = Schema.RequiredMode.REQUIRED,
				description = "星级（**必填**；须为精确整数（BigDecimal setScale(0,UNNECESSARY)，小数/非数字 → 400 star 无效）；"
						+ "无范围校验；0 → 落库 NULL（响应 star=null））",
				example = "5")
		public Object star;

		@Schema(
				description = "评价图片（可选；字符串 → 单元素；数组 → 逐元素 String.valueOf；其他类型 → 400 pics 格式错误；"
						+ "落库逗号拼接 rate_pic + rate_pic_num）",
				example = "[\"https://example.com/rate/1.jpg\"]")
		public Object pics;
	}
}