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

package cn.shopex.ecshopx.datacube.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；商品统计数据成功信封（**列表分支**，export 非真）。
 * 对应 {@code ResponseEntity.ok(Map.of("data", Map.of("list", list)))}（GoodsDataController:107）——
 * **Dingo 信封仅 data 键，无 code/msg**；data **恒 1 键 list（无 total_count）**。
 * 行恒 7 键（{@code AdminGoodsDataListService.getGoodsDataList}:80-99）：
 * no/sap_code/top_level/product/quantity/fix_price/settle_price。
 * 末行恒为总计行（no="总计"，sap_code/top_level/product=""，quantity/fix_price/settle_price 为合计）。
 * fix_price/settle_price 为分→元字符串（BigDecimal 除 100，2 位 HALF_UP，toPlainString）。
 * item_id 缺失或商品不存在的聚合行被跳过。
 */
@Schema(name = "DatacubeGoodsDataListSuccessEnvelope")
public class DatacubeGoodsDataListSuccessEnvelopeDoc {

	@Schema(description = "统计数据（Dingo 信封，仅 data 键；恒 1 键 list）")
	public DatacubeGoodsDataListDataDoc data;

	@Schema(name = "DatacubeGoodsDataListData")
	public static class DatacubeGoodsDataListDataDoc {

		@Schema(description = "商品统计行（末行恒为总计行）")
		public List<DatacubeGoodsDataRowDoc> list;
	}

	@Schema(name = "DatacubeGoodsDataRow", description = "商品统计行（恒 7 键；末行为总计行）")
	public static class DatacubeGoodsDataRowDoc {

		@Schema(description = "行号（数据行为 Integer 自增 1..n；总计行恒字符串 \"总计\"）", example = "1")
		public Object no;

		@Schema(description = "商品编码（item_bn，null 归 \"\"；总计行恒 \"\"）", example = "SAP001")
		public String sap_code;

		@Schema(description = "顶级分类名（按 item_category 路径首段；null 归 \"\"；总计行恒 \"\"）", example = "食品")
		public String top_level;

		@Schema(description = "商品名（item_name 去除 #；null 归 \"\"；总计行恒 \"\"）", example = "进口牛奶")
		public String product;

		@Schema(description = "销量（SUM sales_count，null 归 0；总计行为合计）", example = "10")
		public Long quantity;

		@Schema(description = "定价金额（分→元字符串，2 位 HALF_UP；总计行为合计）", example = "100.00")
		public String fix_price;

		@Schema(description = "结算金额（分→元字符串，2 位 HALF_UP；总计行为合计）", example = "90.00")
		public String settle_price;
	}
}