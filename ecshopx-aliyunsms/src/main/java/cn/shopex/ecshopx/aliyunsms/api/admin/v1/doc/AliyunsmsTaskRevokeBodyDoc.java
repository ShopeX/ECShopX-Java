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

package cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；群发任务撤销请求体（{@code TaskController.revokeTask} 消费的 1 键）。
 * Content-Type 含 application/json 时 query/form 与 body 合并（body 优先）；否则仅取 body。
 */
@Schema(name = "AliyunsmsTaskRevokeBody", description = "群发任务撤销入参（1 键必填）")
public class AliyunsmsTaskRevokeBodyDoc {

	@Schema(
			description =
					"任务 id（必填正整数；缺失/非法/≤0 报「id必填」；须本公司等待中（status=1）任务，否则「当前任务不能撤销」；"
							+ "距发送时间不足 5 分钟报「发送前5分钟不能撤销」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object id;
}