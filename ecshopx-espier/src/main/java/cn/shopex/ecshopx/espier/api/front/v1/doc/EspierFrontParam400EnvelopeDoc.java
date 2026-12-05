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

package cn.shopex.ecshopx.espier.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；front BadRequest 嵌入 400 信封（类级 DingoResponse badRequest=DINGO_400 → GlobalExceptionHandler dingoStyleError → HTTP 200 {data:{message,status_code:400}}，无 code 键）。
 */
@Schema(name = "EspierFrontParam400Envelope")
public class EspierFrontParam400EnvelopeDoc {

	@Schema(description = "嵌入 400 data（BadRequestException + 类级 DINGO_400 → HTTP 200，无 code 键）")
	public EspierFrontParam400Data data;

	@Schema(name = "EspierFrontParam400Data")
	public static class EspierFrontParam400Data {

		@Schema(description = "错误文案（请上传文件数据/上传文件内容为空/mineType错误/格式或大小限制文案）", example = "请上传文件数据")
		public String message;

		@Schema(description = "嵌入状态码，固定 400", example = "400")
		public Integer status_code;
	}
}
