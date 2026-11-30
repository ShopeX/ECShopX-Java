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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；设置店铺收款主体业务失败信封（**标准 ApiResult 包装**，{@code paymentSubjectDingoStyle}，
 * DistributorController:948-953）。HTTP 200，{code:200, msg:success, data:{message, status_code}}。
 * status_code=422（payment_subject参数错误，只能为0（平台）或1（店铺） / 服务 ResourceException 文案）；
 * status_code=500（payment_subject 缺失/null/空串 → SQLSTATE[HY000]... Incorrect integer value 文案）。
 * 注意区别于普通 Dingo 失败信封（无 code/msg 外层）。
 */
@Schema(
		name = "DistributionPaymentSubjectSetFailEnvelope",
		description = "收款主体业务失败（ApiResult 包装，data.status_code=422/500）")
public class DistributionPaymentSubjectSetFailEnvelopeDoc {

	@Schema(description = "业务码，固定 200（HTTP 亦 200）", example = "200")
	public Integer code;

	@Schema(description = "提示文案，固定 success", example = "success")
	public String msg;

	@Schema(description = "错误详情")
	public DistributionPaymentSubjectSetFailDataDoc data;

	@Schema(name = "DistributionPaymentSubjectSetFailData")
	public static class DistributionPaymentSubjectSetFailDataDoc {

		@Schema(description = "错误文案", example = "payment_subject参数错误，只能为0（平台）或1（店铺）")
		public String message;

		@Schema(description = "嵌入状态码：422 参数错误 / 500 SQLSTATE 整型列错误", example = "422")
		public Integer status_code;
	}
}