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
 * 仅 OpenAPI 文档；汇付提现业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：**ecshopx-hfpay 无包级 ExceptionAdvice**，{@code GlobalExceptionHandler} 类级 @DingoResponse(resource=DINGO) 分支：
 * ResourceException 写出 {"data":{message,status_code:422}}（嵌入码可覆盖；无真实 422）。
 * 本端点全部失败为 ResourceException（类级 badRequest=DINGO_400 无可达 BadRequest 路径）：
 * 提现操作请在10:00:00-23:59:59进行（业务时区 10:00 前）；请选择店铺（distributor_id 缺失/非法/≤0）；
 * 请输入提现金额（空白）；提现金额不低于0.01元的数字（非数字/负数/低于 0.01/超两位小数）；
 * 未查询到汇付账户（无 status=3 且 apply_type 1/2 入驻行，或 user_cust_id/acct_id 空白）；未开启手动提现（withdraw_method≠2）；
 * 未绑定银行卡（无 is_cash=1 卡或 bind_card_id 空白）；汇付天下参数未配置（配置/证书缺失）；
 * 汇付 qry001 resp_desc 透传（resp_code≠C00000；desc null → 空串）；可提现余额不足（余额 ≤0 或金额超余额）；
 * 可提现余额未满足提现限额（余额 − 留存金额 <0）；提现记录创建失败（insert 后重查 null）。
 * 不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "HfpayWithdrawBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；类级 Dingo resource=DINGO）")
public class HfpayWithdrawBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public HfpayWithdrawBizFailDataDoc data;

	@Schema(name = "HfpayWithdrawBizFailData")
	public static class HfpayWithdrawBizFailDataDoc {

		@Schema(
				description =
						"错误文案：提现操作请在10:00:00-23:59:59进行 / 请选择店铺 / 请输入提现金额 / 提现金额不低于0.01元的数字 /"
								+ " 未查询到汇付账户 / 未开启手动提现 / 未绑定银行卡 / 汇付天下参数未配置 /"
								+ " 可提现余额不足 / 可提现余额未满足提现限额 / 提现记录创建失败 / 汇付 resp_desc 透传（可为空串）",
				example = "可提现余额不足")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}