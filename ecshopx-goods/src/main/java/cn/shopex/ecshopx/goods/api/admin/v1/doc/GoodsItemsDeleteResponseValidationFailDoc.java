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
 * 仅 OpenAPI 文档；删除商品响应数据路径参数校验失败体（**HTTP 仍 200**，ItemsController.deleteItemsResponseData）。
 * item_id 非数字/<1 时控制器直接返回 ApiResult.ok(validation422Body(...))：
 * {code:200,msg:success,data:{message:"删除商品出错.",status_code:422,errors:{item_id:[...]}}}。
 * errors 码：非数字 → validation.integer；<1 → validation.min.numeric。
 */
@Schema(
		name = "GoodsItemsDeleteResponseValidationFail",
		description = "路径 item_id 校验失败（HTTP 200，data.status_code=422 + errors）")
public class GoodsItemsDeleteResponseValidationFailDoc {

	@Schema(description = "业务码，固定 200（HTTP 200）", example = "200")
	public Integer code;

	@Schema(description = "提示文案，固定 success", example = "success")
	public String msg;

	@Schema(description = "校验错误详情")
	public GoodsItemsDeleteResponseValidationDataDoc data;

	@Schema(name = "GoodsItemsDeleteResponseValidationData")
	public static class GoodsItemsDeleteResponseValidationDataDoc {

		@Schema(description = "错误文案，固定 删除商品出错.", example = "删除商品出错.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;

		@Schema(description = "字段错误（item_id → [validation.integer] 非数字 / [validation.min.numeric] <1）",
				example = "{\"item_id\":[\"validation.integer\"]}")
		public Map<String, List<String>> errors;
	}
}