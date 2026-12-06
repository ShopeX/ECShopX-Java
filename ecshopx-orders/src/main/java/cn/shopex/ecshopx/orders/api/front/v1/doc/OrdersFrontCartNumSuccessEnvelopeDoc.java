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

/**
 * 仅 OpenAPI 文档；H5 改商品数量成功信封（标准 ApiResult，front CartController.updateCartNum）。
 * 证据：WxappUpdateCartNumService.updateCartNum ——
 * num≤0（含缺省）→ DELETE 行，data={status:true}；
 * num>0 → 加购核心覆盖数量后回读，data=**24 键**行（toColumnNamesMapWxappNoPoint，25 键去 point）；
 * 加购核心返回 {status:Boolean} 形态时原样透传（删除分支 {status:true}）。
 * 失败：嵌入 422（参数错误/数据错误/加购核心业务文案）、嵌入 400（num null/非数字）。
 */
@Schema(name = "OrdersFrontCartNumSuccessEnvelope")
public class OrdersFrontCartNumSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "**双形态**：更新成功=24 键行（无 point）；删除={status:true}",
			oneOf = {
				OrdersFrontCartNumRowDoc.class,
				OrdersFrontCartNumStatusDoc.class
			})
	public Object data;

	@Schema(name = "OrdersFrontCartNumRow", allOf = {OrdersFrontCartLineBaseDoc.class},
			description = "更新结果行（**24 键**=基础 25 键去 point——基类中的 point 键本端点实际不出现；回读 DB 原值）")
	public static class OrdersFrontCartNumRowDoc {

		@Schema(description = "数量（回读 DB 更新后 Int）", example = "3")
		public Integer num;
	}

	@Schema(name = "OrdersFrontCartNumStatus", description = "删除结果（num≤0；恒 1 键）")
	public static class OrdersFrontCartNumStatusDoc {

		@Schema(description = "恒 true", example = "true")
		public Boolean status;
	}
}