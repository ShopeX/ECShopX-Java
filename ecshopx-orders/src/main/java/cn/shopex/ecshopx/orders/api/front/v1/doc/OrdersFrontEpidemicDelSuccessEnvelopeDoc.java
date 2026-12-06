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
 * 仅 OpenAPI 文档；H5 删除疫情登记成功信封（标准 ApiResult，front WxappOrderController.delEpidemicRegister）。
 * 证据：控制器恒返回 data={status:true}（服务成功后）。
 * 副作用：**软删** UPDATE order_epidemic_register.is_use=0（WHERE id+company+user；@Transactional）。
 * 失败统一文案「未查询到更新数据」（id 空白/非数字/超范围/归属不符/更新 0 行）→ 嵌入 422。
 */
@Schema(name = "OrdersFrontEpidemicDelSuccessEnvelope")
public class OrdersFrontEpidemicDelSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public OrdersFrontEpidemicDelDataDoc data;

	@Schema(name = "OrdersFrontEpidemicDelData")
	public static class OrdersFrontEpidemicDelDataDoc {

		@Schema(description = "恒 true", example = "true")
		public Boolean status;
	}
}