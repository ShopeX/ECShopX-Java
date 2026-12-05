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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；图片验证码 data（恒 2 键 **camelCase**，generateImageVcode）。imageToken=32 字节随机熵 MD5 hex（32 位）；imageData=data:image/png;base64 前缀 + 150x48 PNG（4 位字符，字母表去混淆 ABCDEFGHJKLMNPQRSTUVWXYZ23456789）。Redis distributor-{type}:company{companyId}:{token} TTL 300 秒（校验不区分大小写，一次性）。
 */
@Schema(name = "DistributionImageVcodeData")
public class DistributionImageVcodeDataDoc {

	@Schema(description = "验证码 token（MD5 hex 32 位，短信接口回传）", example = "9e107d9d372bb6826bd81d3542a419d6")
	public String imageToken;

	@Schema(description = "PNG data URL（base64）", example = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUg==")
	public String imageData;
}
