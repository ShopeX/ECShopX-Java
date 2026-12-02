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
 * 仅 OpenAPI 文档；店铺分账开关业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：**ecshopx-hfpay 无包级 ExceptionAdvice**，{@code GlobalExceptionHandler} 类级 @DingoResponse
 * （resource=DINGO/badRequest=DINGO_422）分支：Resource/BadRequest 均写出 {"data":{message,status_code:422}}（无真实 400/422）。
 * 本端点可达文案：请先在分账及结算-基础配置中开启分账（hfpay_ledger_config 无行或 is_open≠true）；
 * 请确认修改数据是否正确（company_id+distributor_id 店铺行不存在，含 distributor_id 回落 0 无对应行）。
 * distributor_id/is_open 非法值均宽松处理不报错。不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "HfpayEnterapplyOpenSplitBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；类级 Dingo）")
public class HfpayEnterapplyOpenSplitBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public HfpayEnterapplyOpenSplitBizFailDataDoc data;

	@Schema(name = "HfpayEnterapplyOpenSplitBizFailData")
	public static class HfpayEnterapplyOpenSplitBizFailDataDoc {

		@Schema(
				description = "错误文案：请先在分账及结算-基础配置中开启分账 / 请确认修改数据是否正确",
				example = "请先在分账及结算-基础配置中开启分账")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}