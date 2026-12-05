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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 买单核销软失败信封（**HTTP 200 成功包装**，非错误）。
 * 证据：{@code UserDiscountConsumCardService.userConsumeCardUpdate}——复查无行或
 * UPDATE status IN (1,4) 守卫未命中（并发已核销，ECX-10899）→ Map.of("status", false)，
 * 控制器包层后 data={status:{status:false}}；不抛异常、不写核销日志/模板消息。
 */
@Schema(name = "KaquanFrontConsumeSoftFailEnvelope", description = "核销软失败（HTTP 200，data.status.status=false）")
public class KaquanFrontConsumeSoftFailEnvelopeDoc {

	@Schema(description = "业务码，固定 200（软失败仍成功包装）", example = "200")
	public Integer code;

	@Schema(description = "提示文案，固定 success", example = "success")
	public String msg;

	@Schema(description = "双层 status 包裹")
	public KaquanFrontConsumeSoftFailWrapDoc data;

	@Schema(name = "KaquanFrontConsumeSoftFailWrap")
	public static class KaquanFrontConsumeSoftFailWrapDoc {

		@Schema(description = "恒 false（更新未命中/复查无行）", example = "false")
		public Boolean status;
	}
}