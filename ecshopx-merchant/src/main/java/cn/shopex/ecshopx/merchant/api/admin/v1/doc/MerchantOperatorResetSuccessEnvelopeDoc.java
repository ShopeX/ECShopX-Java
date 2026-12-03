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

package cn.shopex.ecshopx.merchant.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；平台重置商户密码成功信封（**标准 ApiResult**，{@code ApiResult.ok(Map.of("status", true))}，
 * MerchantOperatorController.resetOperatorAccount:579）。data 恒 1 键 status（布尔，固定 true）。
 * 副作用（3 项）：
 * ① UPDATE operators SET password=BCrypt(随机 6 位数字 100000-999999) WHERE operator_id AND company_id
 * （CompanysMerchantOperatorPasswordResetService.resetForMerchantConsole:41-59，@Transactional，**公司范围校验**；
 * 账号查无 → 422「该账号不存在」；UPDATE 0 行 → 422「未查询到更新数据」）；
 * ② 异步通知：dispatchJob MERCHANT_RESET_PASSWORD_NOTICE（ASYNC + REDIS，sms 队列；payload company_id/mobile〔列原值〕/password〔新明文〕）——
 * 短信发送在队列消费侧，失败不影响本响应；
 * ③ 操作日志 shopOperatorLogsWrite.addLogs（log_type=operator，operator_name=平台重置商户密码；**异常吞掉**不影响响应）。
 * 新密码不在响应中返回（仅经异步短信通知）。@Activated(routeAlias="merchant.operator.update")。
 */
@Schema(name = "MerchantOperatorResetSuccessEnvelope")
public class MerchantOperatorResetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "重置结果（恒 1 键）")
	public MerchantOperatorResetDataDoc data;

	@Schema(name = "MerchantOperatorResetData")
	public static class MerchantOperatorResetDataDoc {

		@Schema(description = "固定布尔 true（新密码经异步短信通知，不在响应中返回）", example = "true")
		public Boolean status;
	}
}