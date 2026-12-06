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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 图片码成功信封（标准 ApiResult，front MembersController.getImageVcode）。
 * 证据：{@code AdminMemberRegisterSettingService.generateImageVcode}——4 位随机字符 →
 * token=MD5(32 字节随机熵)，答案写 Redis（TTL 300s，**答案不返回**）→ PNG 渲染。
 * data 恒 2 键 imageToken/imageData（**驼峰键**，区别多数端点 snake_case）。
 * 副作用：Redis 图片码写入（TTL 300s；校验命中删除一次性）。
 */
@Schema(name = "MembersFrontImageVcodeSuccessEnvelope")
public class MembersFrontImageVcodeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "图片码结果（恒 2 键，驼峰）")
	public MembersFrontImageVcodeDataDoc data;

	@Schema(name = "MembersFrontImageVcodeData")
	public static class MembersFrontImageVcodeDataDoc {

		@Schema(description = "图片码 token（MD5  hex 32 位；后续校验接口作 token 入参）", example = "5d41402abc4b2a76b9719d911017c592")
		public String imageToken;

		@Schema(description = "PNG 图片 data URI（data:image/png;base64,...；4 位字符）", example = "data:image/png;base64,iVBORw0KGgo=")
		public String imageData;
	}
}
