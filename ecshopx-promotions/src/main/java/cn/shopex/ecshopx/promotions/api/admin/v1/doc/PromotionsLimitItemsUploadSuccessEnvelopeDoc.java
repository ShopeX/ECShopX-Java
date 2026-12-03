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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；上传限购商品成功信封（标准 ApiResult，LimitSaleItemUploadService.uploadLimitItems）。
 * data 恒 2 键 total_count（Integer 数据行数）/list（**二维数组**，首行表头已跳过；空行 → []）。
 * 单元格类型：字符串→string、布尔→boolean、整数→int/long（narrowNumericCellValue）、小数→double、
 * 日期格式→ISO LocalDateTime 字符串（如 2026-12-10T00:00）、空白→""；ERROR 单元格 → 422 错误码字符串。
 * **本端点只解析回显、零落库**（保存走 /limit_items_save）。POST 触发 @ShopLog。@Activated(routeAlias="promotions.limit_items.upload")。
 */
@Schema(name = "PromotionsLimitItemsUploadSuccessEnvelope")
public class PromotionsLimitItemsUploadSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "解析结果（恒 2 键）")
	public PromotionsLimitItemsUploadDataDoc data;

	@Schema(name = "PromotionsLimitItemsUploadData")
	public static class PromotionsLimitItemsUploadDataDoc {

		@Schema(description = "数据行数（Integer，不含表头；1-20000）", example = "2")
		public Integer total_count;

		@Schema(description = "数据行二维数组（每行单元格数组 [店铺码,商品货号,限购数量,...]；空行 []；类型见类注释）",
				example = "[[\"S001\",\"BN1001\",2],[\"S002\",\"BN1002\",5]]")
		public List<List<Object>> list;
	}
}