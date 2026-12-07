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

package cn.shopex.ecshopx.salesperson.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；门店签到码成功信封（salesperson front
 * SalespersonController.getSigninQrcode → SalespersonSigninQrcodeService.getSigninQrcode）。
 *
 * <p>**外层不是标准 ApiResult**：返回 {@code Map.of("data", data)} —— **只有 data，无 code/msg**。
 *
 * <p>data 恒 **2 键**：{@code base64Image}（data URL）与 {@code access_token}（Hashids 令牌）。
 * **二维码内容为 {@code pages/index?type={type}&cid={companyId}&t={token}}**，
 * 尺寸 120×120、margin 0；**data URL 前缀写死 image/jpg，实际字节是 PNG**。
 *
 * <p>**副作用（GET 但有写 Redis）**：自增 {@code salesperson:signin:times:{nowSec}}（TTL 60s）生成序号，
 * 以 Hashids(nowSec, 12) 编码为 token；写 {@code salesperson:signin:{token}} 载荷
 * （exp/time/status/distributor_id/salesperson_id），**TTL 默认 3720s、exp 默认 now+120s**；
 * 配置 {@code ecshopx.salesperson.pc-wxcode-login-seconds} 为正整数时两者同取该值。
 */
@Schema(
		name = "SalespersonFrontSigninQrcodeSuccessEnvelope",
		description = "门店签到码成功信封（**外层只有 data**；data 恒 2 键 base64Image/access_token）")
public class SalespersonFrontSigninQrcodeSuccessEnvelopeDoc {

	@Schema(description = "签到码（恒 2 键）")
	public SalespersonFrontSigninQrcodeDataDoc data;

	@Schema(name = "SalespersonFrontSigninQrcodeData", description = "签到码数据（2 键）")
	public static class SalespersonFrontSigninQrcodeDataDoc {

		@Schema(
				description = "二维码 data URL（**前缀写死 data:image/jpg;base64,，实际为 PNG 字节**；"
						+ "内容 pages/index?type=…&cid=…&t=…，120×120）",
				example = "data:image/jpg;base64,iVBORw0KGgo=")
		public String base64Image;

		@Schema(
				description = "签到令牌（Hashids(当前秒, 长度 12) 编码的自增序号；同时作为 Redis 键后缀与二维码 t 参数）",
				example = "Ab3xY9kZq1w2")
		public String access_token;
	}
}