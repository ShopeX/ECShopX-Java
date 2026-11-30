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
 * 仅 OpenAPI 文档；成功信封，对应运行时 {@code ApiResult.ok(Map.of("status", ok))}
 * （is_open 返回布尔开通态，schema 独立命名）。
 */
@Schema(name = "AdapayIsOpenSuccessEnvelope")
public class AdapayIsOpenSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "开通态")
	public AdapayIsOpenDataDoc data;

	@Schema(name = "AdapayIsOpenData")
	public static class AdapayIsOpenDataDoc {

		@Schema(
				description =
						"是否已完成开户：进件 succeeded + 入驻 succeeded + 证照审核 P（step=4）才为 true；"
								+ "否则 false（含超时回退）",
				example = "true")
		public Boolean status;
	}
}