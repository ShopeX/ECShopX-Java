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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；推广码日志成功信封（标准 ApiResult，popularize front PromoterController.logPromoterQrcode）。
 *
 * <p>证据：控制器恒 {@code Map.of("status", Boolean.TRUE)} —— data 恒 1 键 **status=true（布尔）**，
 * 与入参内容无关（入参只写 DEBUG 日志）。**无业务失败分支**（不校验、不写库、不调第三方）。
 */
@Schema(name = "PopularizeFrontQrcodeLogSuccessEnvelope")
public class PopularizeFrontQrcodeLogSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PopularizeFrontQrcodeLogDataDoc data;

	@Schema(name = "PopularizeFrontQrcodeLogData")
	public static class PopularizeFrontQrcodeLogDataDoc {

		@Schema(description = "恒布尔 true（与入参无关）", example = "true")
		public Boolean status;
	}
}