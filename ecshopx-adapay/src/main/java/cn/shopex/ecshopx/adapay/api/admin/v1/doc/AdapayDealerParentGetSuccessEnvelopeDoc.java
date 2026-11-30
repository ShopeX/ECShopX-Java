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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；成功信封，对应运行时 {@code ApiResult.ok(Map)}
 * （{@code DealerParentIdService.getDealerParentId}，3 固定键）。
 */
@Schema(name = "AdapayDealerParentGetSuccessEnvelope")
public class AdapayDealerParentGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "主经销商账号信息")
	public AdapayDealerParentGetDataDoc data;

	@Schema(name = "AdapayDealerParentGetData")
	public static class AdapayDealerParentGetDataDoc {

		@Schema(description = "JWT operator_type 原值（trim 后，保留大小写；本接口成功时必为 dealer 形态）", example = "dealer")
		public String operator_type;

		@Schema(description = "主经销商 operator_id（子账号解析为 dealer_parent_id；主账号原样）", example = "1")
		public Long operator_id;

		@Schema(description = "主经销商 operator_id（与 operator_id 同值）", example = "1")
		public Long dealer_parent_id;
	}
}