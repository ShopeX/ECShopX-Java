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
 * 仅 OpenAPI 文档；App 图片验证码成功信封，对应
 * {@code ApiResult.ok(OperatorsImageVcodeService.generateAppImageVcode(type))}：
 * data 恒 2 键 {imageToken,imageData}。token 为 32 位随机熵 MD5 hex；
 * imageData 为 150x48 PNG 的 data URL（data:image/png;base64,...）；
 * 验证码 4 字符（字母表 ABCDEFGHJKLMNPQRSTUVWXYZ23456789），Redis admin-{type}:{token} TTL 300 秒，
 * 校验忽略大小写、命中即删（一次性）。
 */
@Schema(name = "CompanysOperatorAppImageVcodeSuccessEnvelope")
public class CompanysOperatorAppImageVcodeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "图片验证码（恒 2 键）")
	public CompanysOperatorAppImageVcodeDataDoc data;

	@Schema(name = "CompanysOperatorAppImageVcodeData")
	public static class CompanysOperatorAppImageVcodeDataDoc {

		@Schema(
				description = "验证码令牌（32 位 hex：32 字节随机熵的 MD5；提交校验时回传，Redis 键 admin-{type}:{token}）",
				example = "098f6bcd4621d373cade4e832627b4f6")
		public String imageToken;

		@Schema(
				description = "验证码图片（150x48 PNG data URL：data:image/png;base64,{Base64}；4 字符干扰线图形）",
				example =
						"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==")
		public String imageData;
	}
}