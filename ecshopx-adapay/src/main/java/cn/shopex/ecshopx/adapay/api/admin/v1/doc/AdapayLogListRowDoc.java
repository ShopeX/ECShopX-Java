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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；操作日志列表行，对应 {@code AdapayLogListService.getList}
 * （content/create_time/create_date 三键）。
 */
@Schema(name = "AdapayLogListRow", description = "操作日志行（3 键）")
public class AdapayLogListRowDoc {

	@Schema(
			description = "日志文案（写入时拼装的中文句子，如「用户{操作者}重置了经销商{名称}密码」；null → 空串）",
			example = "用户admin重置了经销商示例经销商密码")
	public String content;

	@Schema(description = "创建时间（Unix 秒；库值原样，可为 null）", nullable = true, example = "1700000000")
	public Integer create_time;

	@Schema(
			description = "创建时间格式化 yyyy-MM-dd HH:mm:ss（Asia/Shanghai；create_time null 时空串）",
			example = "2023-11-15 06:13:20")
	public String create_date;
}