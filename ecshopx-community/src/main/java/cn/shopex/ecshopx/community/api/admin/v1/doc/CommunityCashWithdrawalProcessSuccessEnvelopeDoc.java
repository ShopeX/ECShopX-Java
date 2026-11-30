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

package cn.shopex.ecshopx.community.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；处理团长佣金提现申请成功信封，对应运行时
 * {@code ApiResult.ok(Map.of("status", ok))}（process 成功路径恒 true，失败走异常信封）。
 */
@Schema(name = "CommunityCashWithdrawalProcessSuccessEnvelope")
public class CommunityCashWithdrawalProcessSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "处理结果（单键 status）")
	public CommunityCashWithdrawalProcessDataDoc data;

	@Schema(name = "CommunityCashWithdrawalProcessData")
	public static class CommunityCashWithdrawalProcessDataDoc {

		@Schema(description = "处理成功恒为 true（argee 打款受理/完成、reject 已拒绝；失败走异常信封）", example = "true")
		public Boolean status;
	}
}