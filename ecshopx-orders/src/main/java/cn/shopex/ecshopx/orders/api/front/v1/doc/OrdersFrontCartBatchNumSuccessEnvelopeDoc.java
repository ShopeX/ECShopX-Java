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

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 批量改数量成功信封（标准 ApiResult，front CartController.batchUpdateCartNum）。
 * 证据：WxappBatchUpdateCartNumService.batchUpdateCartNum —— data=逐行结果数组（元素=回读行
 * OrdersCartColumnNamesMapSupport.toColumnNamesMap **25 键**，更新成功行 num **覆写为入参原值**（可为字符串/小数原样）；
 * 负数不更新行 num=回读 Int）。cart 空数组 → data=[]。
 * 行未命中/更新 0 行 → 嵌入 422 未查询到更新数据；参数缺失 → 嵌入 400。
 */
@Schema(name = "OrdersFrontCartBatchNumSuccessEnvelope")
public class OrdersFrontCartBatchNumSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "逐行结果数组（元素 25 键 cart 列名行；更新成功行 num=入参原值；空 cart → []）")
	public List<OrdersFrontCartBatchNumRowDoc> data;

	@Schema(name = "OrdersFrontCartBatchNumRow", allOf = {OrdersFrontCartLineBaseDoc.class},
			description = "批量改数量结果行（基础 25 键；num 更新成功时覆写为入参原值——类型随入参）")
	public static class OrdersFrontCartBatchNumRowDoc {

		@Schema(description = "数量（更新成功=入参原值原样（Number/字符串/小数）；负数不更新=回读 Int）", example = "3")
		public Object num;
	}
}