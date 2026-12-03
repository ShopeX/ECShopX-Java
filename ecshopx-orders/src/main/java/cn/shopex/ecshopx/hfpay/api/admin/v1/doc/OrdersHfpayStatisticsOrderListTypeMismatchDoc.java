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

package cn.shopex.ecshopx.hfpay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；分账统计列表真实 HTTP 400（**标准 ApiResult 平信封**）：
 * distributor_id/page/page_size 为 int 绑定，非数字 → Spring MethodArgumentTypeMismatchException →
 * {@code GlobalExceptionHandler.handleTypeMismatch:283-287} → HTTP 400 {code:400,msg:"参数类型错误: {name}"}（NON_NULL，data 省略）。
 */
@Schema(name = "OrdersHfpayStatisticsOrderListTypeMismatch")
public class OrdersHfpayStatisticsOrderListTypeMismatchDoc {

	@Schema(description = "业务码，固定 400", example = "400")
	public Integer code;

	@Schema(description = "错误文案：参数类型错误: distributor_id / page / page_size", example = "参数类型错误: page")
	public String msg;
}