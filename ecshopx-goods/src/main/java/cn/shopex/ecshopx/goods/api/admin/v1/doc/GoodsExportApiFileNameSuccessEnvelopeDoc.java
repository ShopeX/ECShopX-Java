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
 * 仅 OpenAPI 文档；导出商品 API 文件名成功信封（**标准 ApiResult**，ExportItemsController.exportItemsDataApiReturn）。
 * **data 双形态**：item_bn 模糊命中为空 → {list:[],total_count:0}（EmptyItemBnList）；
 * 否则过滤 JSON 写 Redis（export_key:{url}，TTL 86400s）→ {url}（UrlReady）。
 * url 为 Unix 秒 + 3 位随机数（111..999）拼接字符串，供后续导出 API 按 key 取回过滤条件。
 * @Activated(routeAlias="goods.export"，与 /export 共用别名)。
 */
@Schema(name = "GoodsExportApiFileNameSuccessEnvelope")
public class GoodsExportApiFileNameSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "结果（双形态：过滤已缓存 {url}；item_bn 无命中 {list:[],total_count:0}）",
			oneOf = {
				GoodsExportApiFileNameUrlReadyDoc.class,
				GoodsExportApiFileNameEmptyDoc.class
			})
	public Object data;

	@Schema(name = "GoodsExportApiFileNameUrlReady", description = "过滤条件已缓存（Redis export_key:{url}，TTL 24h）")
	public static class GoodsExportApiFileNameUrlReadyDoc {

		@Schema(description = "文件名后缀（Unix 秒 + 3 位随机数 111..999 拼接字符串；Redis key export_key:{url}）", example = "1764567890123")
		public String url;
	}

	@Schema(name = "GoodsExportApiFileNameEmpty", description = "item_bn 无命中（空列表形态）")
	public static class GoodsExportApiFileNameEmptyDoc {

		@Schema(description = "恒空数组 []", example = "[]")
		public List<Object> list;

		@Schema(description = "恒 0", example = "0")
		public Integer total_count;
	}
}