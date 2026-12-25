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
 * 仅 OpenAPI 文档；H5 用户评价成功信封（标准 ApiResult，front WxappTradeRateController.addRate）。
 * 证据：WxappTradeRateAddRateTxService.addRateInternal ——
 * **两种 data 形态**：至少一行新建 → data=**新建评价行数组**（每行 19 键，tradeRateEntityToSnakeMap:203-232；
 * 同单同 item 已有评价的行静默跳过）；全部行被跳过 → data=**{status:0}**（见 OrdersFrontRateCreateIdleEnvelope）。
 * 副作用（@Transactional）：先扫完全部 rates，任一条命中禁用词则整单不入库；
 * 逐行 INSERT trade_rate（star 1–5、rate_pic 逗号拼接、空串不计图、
 * review_status 按审核设置判定 PENDING 或 PUBLISHED、order_type=normal/pointsmall、
 * unionid 取 claims）+ 按标签关键词写 trade_rate_tag_rel
 * + UPDATE normal_orders_items.is_rate=true（非 1 行 → 422 订单商品不存在）；
 * 末尾 UPDATE normal_orders.is_rate=true（非 1 行 → 422 订单不存在）；无异步/第三方。
 */
@Schema(name = "OrdersFrontRateCreateSuccessEnvelope")
public class OrdersFrontRateCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@ArraySchema(
			schema = @Schema(implementation = OrdersFrontRateCreateRowDoc.class),
			arraySchema = @Schema(description = "新建评价行数组（每行 19 键；重复评价行跳过；全部跳过 → {status:0} 形态）"))
	public List<OrdersFrontRateCreateRowDoc> data;

	/** 评价行 19 键。证据：tradeRateEntityToSnakeMap:203-232。 */
	@Schema(name = "OrdersFrontRateCreateRow")
	public static class OrdersFrontRateCreateRowDoc {

		@Schema(description = "评价自增 ID（INSERT 回填）", example = "1")
		public Long rate_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "商品 item ID", example = "1001")
		public Long item_id;

		@Schema(description = "商品 goods ID（商品行解析；缺省 0）", example = "501")
		public Long goods_id;

		@Schema(description = "订单号（字符串）", example = "202612070001")
		public String order_id;

		@Schema(description = "用户 ID（claims）", example = "101")
		public Long user_id;

		@Schema(description = "评价图片（逗号拼接；无图 → 空串）", example = "https://example.com/rate/1.jpg")
		public String rate_pic;

		@Schema(description = "评价图片数", example = "1")
		public Integer rate_pic_num;

		@Schema(description = "评价内容（trim 后）", example = "质量很好，物流快")
		public String content;

		@Schema(description = "内容长度（UTF-8 字节数）", example = "27")
		public Integer content_len;

		@Schema(description = "是否已回复（新建恒 0）", example = "0")
		public Integer is_reply;

		@Schema(description = "是否屏蔽（新建恒 0）", example = "0")
		public Integer disabled;

		@Schema(description = "是否匿名（0/1）", example = "0")
		public Integer anonymous;

		@Schema(description = "星级（入参 star=0 → **null**；其余原值）", example = "5")
		public Integer star;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1765123200")
		public Integer updated;

		@Schema(description = "微信 unionid（claims；可 null）", example = "oX1234567890")
		public String unionid;

		@Schema(description = "商品规格描述（订单行 item_spec_desc；查无 → 空串）", example = "红色")
		public String item_spec_desc;

		@Schema(description = "订单类型（normal / pointsmall 积分商城）", allowableValues = {"normal", "pointsmall"}, example = "normal")
		public String order_type;
	}
}