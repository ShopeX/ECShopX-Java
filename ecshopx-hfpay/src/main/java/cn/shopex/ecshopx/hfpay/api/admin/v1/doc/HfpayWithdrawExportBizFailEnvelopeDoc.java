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
 * 仅 OpenAPI 文档；汇付提现记录导出业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：**ecshopx-hfpay 无包级 ExceptionAdvice**，{@code GlobalExceptionHandler} 类级 @DingoResponse(resource=DINGO) 分支：
 * ResourceException 写出 {"data":{message,status_code:422}}（无真实 422）。
 * 文案：请选择对应的日期范围（start_date/end_date 缺失/空白）；日期格式有误（非 ISO yyyy-MM-dd；本端点两处均为 ResourceException）。
 * distributor_id/order_id/cash_status 非法值宽松忽略不报错；全部参数 String 绑定，无类型不匹配 400。不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "HfpayWithdrawExportBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；类级 Dingo resource=DINGO）")
public class HfpayWithdrawExportBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public HfpayWithdrawExportBizFailDataDoc data;

	@Schema(name = "HfpayWithdrawExportBizFailData")
	public static class HfpayWithdrawExportBizFailDataDoc {

		@Schema(description = "错误文案：请选择对应的日期范围 / 日期格式有误", example = "请选择对应的日期范围")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}