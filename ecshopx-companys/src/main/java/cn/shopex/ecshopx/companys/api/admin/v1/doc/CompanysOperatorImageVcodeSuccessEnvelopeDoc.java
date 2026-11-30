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
 * 仅 OpenAPI 文档；获取图片验证码（PC 运营流程）成功信封，对应
 * {@code OperatorsController.getImageVcode} → {@code ApiResult.ok(OperatorsImageVcodeService.generateImageVcode(type))}。
 * data 恒 2 键：imageToken（32 随机字节 md5 hex）、imageData（150×48 PNG data URL，
 * 4 位字符取自 ABCDEFGHJKLMNPQRSTUVWXYZ23456789）。
 * 验证码短语写入 Redis admin-{type}:{token}（TTL 300 秒），
 * 由 checkImageVcode 大小写不敏感校验并消费（credential img_code / 忘记密码短信）。
 */
@Schema(name = "CompanysOperatorImageVcodeSuccessEnvelope")
public class CompanysOperatorImageVcodeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "图片验证码（恒 2 键，CompanysOperatorImageVcodeData）")
	public CompanysOperatorImageVcodeDataDoc data;

	@Schema(name = "CompanysOperatorImageVcodeData")
	public static class CompanysOperatorImageVcodeDataDoc {

		@Schema(
				description = "验证码 token（32 随机字节的 md5 hex；后续校验配 type 定位 Redis 键 admin-{type}:{token}）",
				example = "9f2c4a1e7b3d5f8091a2b3c4d5e6f708")
		public String imageToken;

		@Schema(
				description = "验证码图片（data:image/png;base64, 前缀的 150×48 PNG；4 位字符，大小写不敏感校验）",
				example = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAJYAAAAwCAYAAAAa...")
		public String imageData;
	}
}