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
 * 仅 OpenAPI 文档；保存分账配置业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：**ecshopx-hfpay 无包级 ExceptionAdvice**，{@code GlobalExceptionHandler} 类级 @DingoResponse
 * （resource=DINGO/badRequest=DINGO_422）分支：BadRequest/Resource 均写出 {"data":{message,status_code:422}}（无真实 400/422）。
 * 文案：费率必填（缺失/空白/非数字）；不支持的业务模式（business_type 非 1/2）；服务费率不得超过30（存储值 >3000）；
 * 代理商商户号必填 / 代理商商户号不能为空；服务商渠道号必填 / 服务商渠道号不能为空；小程序appID必填 / 小程序appid不能为空（business_type=2）；
 * 参数格式错误: hfpay_ledger_config_id（非数字）；未查询到更新数据（更新行不存在）。
 * 「企业id必填」被控制器 JWT company_id>0 前置保证不可达。不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "HfpayLedgerConfigSaveBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；类级 Dingo）")
public class HfpayLedgerConfigSaveBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public HfpayLedgerConfigSaveBizFailDataDoc data;

	@Schema(name = "HfpayLedgerConfigSaveBizFailData")
	public static class HfpayLedgerConfigSaveBizFailDataDoc {

		@Schema(
				description =
						"错误文案：费率必填 / 不支持的业务模式 / 服务费率不得超过30 / 代理商商户号必填・不能为空 /"
								+ " 服务商渠道号必填・不能为空 / 小程序appID必填・appid不能为空 /"
								+ " 参数格式错误: hfpay_ledger_config_id / 未查询到更新数据",
				example = "服务费率不得超过30")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}