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
 * 仅 OpenAPI 文档；汇付提现设置保存业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：**ecshopx-hfpay 无包级 ExceptionAdvice**，{@code GlobalExceptionHandler} 类级 @DingoResponse
 * （resource=DINGO/badRequest=DINGO_422）分支：BadRequest/Resource 均写出 {"data":{message,status_code:422}}（无真实 400/422）。
 * 文案：请选择提现方式（withdraw_method 缺失/空白/负数/非数字）；店铺账号提现金额必填（缺失/空白）；
 * 店铺账号提现金额必须是大于等于0的整数（负数/正则不匹配/元转分超两位小数）；店铺账号提现金额不能超过100万元（>100000000 分）；
 * 未查询到更新数据（更新重查行不存在）。
 * 「企业id必填」被控制器 JWT company_id>0 前置保证不可达。不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "HfpayWithdrawSetSaveBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；类级 Dingo）")
public class HfpayWithdrawSetSaveBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public HfpayWithdrawSetSaveBizFailDataDoc data;

	@Schema(name = "HfpayWithdrawSetSaveBizFailData")
	public static class HfpayWithdrawSetSaveBizFailDataDoc {

		@Schema(
				description =
						"错误文案：请选择提现方式 / 店铺账号提现金额必填 / 店铺账号提现金额必须是大于等于0的整数 /"
								+ " 店铺账号提现金额不能超过100万元 / 未查询到更新数据",
				example = "店铺账号提现金额不能超过100万元")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}