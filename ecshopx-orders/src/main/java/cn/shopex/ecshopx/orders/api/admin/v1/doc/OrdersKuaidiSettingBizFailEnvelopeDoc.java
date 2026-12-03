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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；快递配置业务失败信封（HTTP 仍 200）：
 * kuaidi_type 缺失/空白/非 kdniao・kuaidi100 → BadRequestException「快递类型无效」，
 * 经 OrdersAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）写出 {@code {"data":{message,status_code:422}}}
 * （嵌入码缺省 422；无字段错误/业务码）。
 */
@Schema(
		name = "OrdersKuaidiSettingBizFailEnvelope",
		description = "业务失败（HTTP 200，data.status_code=422，快递类型无效）")
public class OrdersKuaidiSettingBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersKuaidiSettingBizFailDataDoc data;

	@Schema(name = "OrdersKuaidiSettingBizFailData")
	public static class OrdersKuaidiSettingBizFailDataDoc {

		@Schema(description = "错误文案，固定「快递类型无效」", example = "快递类型无效")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}