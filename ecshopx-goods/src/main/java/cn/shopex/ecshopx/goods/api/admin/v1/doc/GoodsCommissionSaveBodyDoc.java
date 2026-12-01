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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；佣金配置保存请求体（{@code @FlexibleBody(required=false) Map}；query/form + body 合并，body 覆盖，
 * Activated 选店 distributor_id 注入）。证据：{@code ItemsCommissionController.saveGoodsCommission} +
 * {@code validateSaveGoodsCommissionInput} + {@code ItemsCommissionSaveService.saveItemsCommission}。
 * item_id/goods_id/commission_type/commission 必填；commission_type 仅 "1"/"2"；
 * commission 原样写入 commission_conf（获取端对 type=2 做 /100 分转元显示）；
 * sku_commission 可选（数组或 JSON 数组字符串），行内仅 item_id/commission 被读取，
 * commission 为 null/空串/0 时删除该 SKU 佣金配置。
 */
@Schema(
		name = "GoodsCommissionSaveBody",
		description = "佣金配置保存请求体（item_id/goods_id/commission_type/commission 必填；sku_commission 可选）")
public class GoodsCommissionSaveBodyDoc {

	@Schema(description = "商品 ID（必填；正整数或数字字符串；缺失/空白/非数字 → 嵌入 422「商品不存在」）", example = "101")
	public Object item_id;

	@Schema(description = "产品 SPU ID（必填；正整数或数字字符串；缺失/空白/非数字 → 嵌入 422「产品不存在」）", example = "11")
	public Object goods_id;

	@Schema(
			description = "佣金计算方式（必填；仅 \"1\" 按比例 / \"2\" 按填写金额；缺失/空白/其他值 → 嵌入 422「佣金类型错误」）",
			example = "1")
	public String commission_type;

	@Schema(
			description =
					"SPU 结算佣金（必填；≥0 的数字或数字字符串；缺失/空白 → 嵌入 422「SPU结算佣金不能为空」；"
							+ "非数字/负数 → 嵌入 422「SPU结算佣金为大于等于0的数字」）。原样存储；type=2 时获取端按分转元（/100）显示",
			example = "10")
	public Object commission;

	@Schema(
			description =
					"SKU 佣金列表（可选；规范形态为对象数组，亦接受 JSON 数组字符串（form 通道）；缺省/null/空白串 → 不处理 SKU）。"
							+ "非数组/元素非对象/非法 JSON → 嵌入 422「SKU佣金格式错误」；行缺 item_id 或非数字 → 嵌入 422「SKU缺少item_id」",
			example = "[{\"item_id\":102,\"commission\":\"5\"}]")
	public List<GoodsCommissionSaveSkuRowDoc> sku_commission;

	@Schema(name = "GoodsCommissionSaveSkuRow", description = "SKU 佣金行（仅 item_id/commission 被读取，其余键忽略）")
	public static class GoodsCommissionSaveSkuRowDoc {

		@Schema(description = "SKU 商品 ID（必填；数字或数字字符串；缺失/非数字 → 嵌入 422「SKU缺少item_id」）", example = "102")
		public Object item_id;

		@Schema(
				description =
						"SKU 结算佣金（可选；null/空串/0/false/空对象/空数组 → 删除该 SKU 佣金配置；"
								+ "其余值须 ≥0 数字，否则嵌入 422「SKU结算佣金为大于等于0的数字」；随 SPU commission_type 存储）",
				example = "5")
		public Object commission;
	}
}