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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；formid 成功信封（标准 ApiResult，promotions front
 * WxaTemplateMsgController.setFormId）。
 *
 * <p>证据：方法**无参数、无方法体逻辑**，恒返回 {@code Map.of("status", Boolean.TRUE)} ——
 * data 恒 1 键 status=true（布尔）。该端点为微信旧版 formId 上报的**兼容占位**：
 * 不读入参、不写库、不调第三方，任何请求体都被忽略。
 */
@Schema(name = "PromotionsFrontFormIdSuccessEnvelope")
public class PromotionsFrontFormIdSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PromotionsFrontFormIdDataDoc data;

	@Schema(name = "PromotionsFrontFormIdData")
	public static class PromotionsFrontFormIdDataDoc {

		@Schema(description = "恒布尔 true（占位实现，与请求内容无关）", example = "true")
		public Boolean status;
	}
}