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
import java.util.Map;

/**
 * 仅 OpenAPI 文档；管理端商品详情成功信封（标准 ApiResult，ItemsController.getItemsDetail）。
 * **data 三形态**（均 HTTP 200）：
 * 1. 详情行（GoodsItemsDetailRow，基础行 + 详情专属键）；
 * 2. 商品不存在/跨公司错误体 {message,status_code:422}（itemNotExistError/getItemsInfoError，经 ApiResult.ok 包装）；
 * 3. 路径 item_id 校验失败体 {message:"获取商品详情出错.",status_code:422,errors:{item_id:[...]}}。
 */
@Schema(name = "GoodsItemsDetailSuccessEnvelope")
public class GoodsItemsDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，固定 200（HTTP 200）", example = "200")
	public Integer code;

	@Schema(description = "提示文案，固定 success", example = "success")
	public String msg;

	@Schema(
			description = "详情数据（三形态：详情行 / 商品不存在错误体 / item_id 校验错误体）",
			oneOf = {
				GoodsItemsDetailRowDoc.class,
				GoodsItemsDetailErrorBodyDoc.class,
				GoodsItemsDetailValidationBodyDoc.class
			})
	public Object data;

	@Schema(name = "GoodsItemsDetailErrorBody", description = "商品不存在/跨公司错误体（HTTP 200，data.status_code=422）")
	public static class GoodsItemsDetailErrorBodyDoc {

		@Schema(description = "错误文案：商品信息不存在，请确认商品ID. / 获取商品信息出错.", example = "商品信息不存在，请确认商品ID.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}

	@Schema(name = "GoodsItemsDetailValidationBody", description = "路径 item_id 校验错误体（HTTP 200，data.status_code=422 + errors）")
	public static class GoodsItemsDetailValidationBodyDoc {

		@Schema(description = "错误文案，固定 获取商品详情出错.", example = "获取商品详情出错.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;

		@Schema(description = "字段错误（item_id → [validation.integer] 非数字 / [validation.min.numeric] <1）",
				example = "{\"item_id\":[\"validation.integer\"]}")
		public Map<String, List<String>> errors;
	}
}