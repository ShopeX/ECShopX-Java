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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；作废token成功信封，对应
 * {@code ApiResult.ok(Map.of("result", Boolean.TRUE))}（OperatorsController.tokenInvalidate:1913）。
 * 副作用：当前 Bearer JWT 加入黑名单（{@code OperatorJwtBlacklistService.addToBlacklist}:42-53，
 * Redis key=前缀+sha256(jwt)，TTL=exp-now 最小 1 秒）；此后该 token 请求被过滤器拒绝（401）。
 * Redis 写异常未捕获 → 500。
 */
@Schema(name = "CompanysTokenInvalidateSuccessEnvelope")
public class CompanysTokenInvalidateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "作废结果（恒 1 键）")
	public CompanysTokenInvalidateDataDoc data;

	@Schema(name = "CompanysTokenInvalidateData")
	public static class CompanysTokenInvalidateDataDoc {

		@Schema(description = "固定 true（当前 token 已加入黑名单）", example = "true")
		public Boolean result;
	}
}