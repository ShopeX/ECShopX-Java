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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；图片验证码成功信封（**标准 ApiResult**，{@code ApiResult.ok({imageToken,imageData})}，
 * MembersController.getImageVcode:427-428）。data 恒 2 键 imageToken + imageData。
 * 证据：{@code AdminMemberRegisterSettingService.generateImageVcode}（:122-140）：随机短语 + md5 token，
 * Redis 存短语（TTL）+ 渲染 PNG → data URL。
 * 副作用：Redis 写验证码短语（带 TTL）。本路由无 @Activated。
 */
@Schema(name = "MembersImageVcodeSuccessEnvelope")
public class MembersImageVcodeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "验证码数据（恒 2 键 imageToken + imageData）")
	public MembersImageVcodeDataDoc data;

	@Schema(name = "MembersImageVcodeData")
	public static class MembersImageVcodeDataDoc {

		@Schema(description = "验证码 token（md5 随机熵；后续校验回传）", example = "a1b2c3d4e5f6...")
		public String imageToken;

		@Schema(description = "验证码图片（data:image/png;base64,... data URL）", example = "data:image/png;base64,iVBORw0KGgo...")
		public String imageData;
	}
}