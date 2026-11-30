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
 * 仅 OpenAPI 文档；团长申请页小程序码成功信封，对应
 * {@code CommunityChiefApplyWxaCodeService.buildChiefApplyWxaCode}：
 * data 单键 base64Image（微信 getwxacodeunlimit JPEG 的 data URI）。
 */
@Schema(name = "CommunityChiefApplyWxaCodeSuccessEnvelope")
public class CommunityChiefApplyWxaCodeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "小程序码（单键 base64Image）")
	public CommunityChiefApplyWxaCodeDataDoc data;

	@Schema(name = "CommunityChiefApplyWxaCodeData")
	public static class CommunityChiefApplyWxaCodeDataDoc {

		@Schema(
				description = "小程序码图片 data URI（data:image/jpg;base64,{微信 getwxacodeunlimit 返回 JPEG 的 Base64}）",
				example = "data:image/jpg;base64,/9j/4AAQSkZJRgABAQAAAQABAAD")
		public String base64Image;
	}
}