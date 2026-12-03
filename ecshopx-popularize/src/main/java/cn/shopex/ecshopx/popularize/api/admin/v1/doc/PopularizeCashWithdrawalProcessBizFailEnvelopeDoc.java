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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；处理佣金提现业务失败信封（HTTP 仍 200）：
 * Resource → **方法级 DINGO_FIXED 固定 422（忽略嵌入码/业务码，无 code 键）**→
 * {@code {"data":{message,status_code:422}}}。
 * message：参数错误（process_type 缺失/非法）/ 处理的佣金提现申请不存在（id 非数字/查无/user_id 非法）/
 * 当前佣金提现正在处理或已完成（status≠apply）/ 未查询到更新数据 / 付款成功，服务器异常，请通过异常处理重试 /
 * 系统错误，请稍后再试 / 渠道 error_desc 原文（缺省：请检查微信支付相关配置是否完成 / 汇付天下参数未配置 / 支付失败）/
 * 登录账号异常（激活校验 Resource）。
 */
@Schema(
		name = "PopularizeCashWithdrawalProcessBizFailEnvelope",
		description = "业务失败（HTTP 200，DINGO_FIXED data.status_code=422）")
public class PopularizeCashWithdrawalProcessBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizeCashWithdrawalProcessBizFailDataDoc data;

	@Schema(name = "PopularizeCashWithdrawalProcessBizFailData")
	public static class PopularizeCashWithdrawalProcessBizFailDataDoc {

		@Schema(description =
				"错误文案：参数错误 / 处理的佣金提现申请不存在 / 当前佣金提现正在处理或已完成 / 未查询到更新数据 /"
						+ " 付款成功，服务器异常，请通过异常处理重试 / 系统错误，请稍后再试 / 渠道错误原文（微信配置/汇付天下参数未配置/支付失败）/ 登录账号异常",
				example = "当前佣金提现正在处理或已完成")
		public String message;

		@Schema(description = "嵌入状态码（DINGO_FIXED 固定 422）", example = "422")
		public Integer status_code;
	}
}