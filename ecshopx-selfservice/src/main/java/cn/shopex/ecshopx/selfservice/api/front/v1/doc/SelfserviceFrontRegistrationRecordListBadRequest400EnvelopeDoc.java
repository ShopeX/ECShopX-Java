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

package cn.shopex.ecshopx.selfservice.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；报名记录列表**分页参数非法**信封（**真实 HTTP 400，标准 ApiResult**）。
 *
 * <p>证据：Controller.parseRegistrationRecordListPage / parseRegistrationRecordListPageSize 抛
 * {@code BadRequestException}；类级 {@code badRequest = NONE} →
 * {@code GlobalExceptionHandler.handleBadRequest} 直出 {@code ApiResult.fail(400, msg)}（不走 Dingo 包装）。
 *
 * <p>可证文案仅两条：**page 格式不正确** / **pageSize 格式不正确**
 * （空白/缺省不报错；前导数字解析后 ≤0 或 &gt; Integer.MAX_VALUE 才报错）。
 */
@Schema(
		name = "SelfserviceFrontRegistrationRecordListBadRequest400Envelope",
		description = "分页参数非法（真实 HTTP 400，标准 ApiResult）")
public class SelfserviceFrontRegistrationRecordListBadRequest400EnvelopeDoc {

	@Schema(description = "业务码，固定 400", example = "400")
	public Integer code;

	@Schema(
			description = "错误文案（page 格式不正确 / pageSize 格式不正确）",
			example = "page 格式不正确",
			allowableValues = {"page 格式不正确", "pageSize 格式不正确"})
	public String msg;
}