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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；浏览任务进度上报请求体（promotions front
 * MemberTasksFrontController.browseReport，**{@code @RequestBody(required = false) Map}**，
 * 非 @FlexibleBody —— **仅接受 JSON body，不合并 query/form**）。
 *
 * <p>证据：控制器读 **task_id / page / stay_seconds 三键**：
 * task_id 与 stay_seconds 经 {@code longVal}（Number 原值；字符串走前导数字解析；null → 0），
 * stay_seconds 再 {@code min(Integer.MAX_VALUE, …)} 截断；page 取 toString().trim()。
 *
 * <p>**三键任一不满足即静默忽略**（服务直接 return，仍返回 accepted=true）：
 * task_id ≤0、page 空白、任务非进行中/非 browse 类型、page 与规则配置不一致、
 * stay_seconds 小于规则要求、或该任务已有未作废完成记录。
 */
@Schema(
		name = "PromotionsFrontMemberTaskBrowseReportBody",
		description = "浏览任务上报请求体（3 键；仅 JSON body，不合并 query/form）")
public class PromotionsFrontMemberTaskBrowseReportBodyDoc {

	@Schema(
			description = "任务 ID（Number 或前导数字字符串；**≤0 时静默忽略本次上报**）",
			example = "12")
	public Object task_id;

	@Schema(
			description =
					"上报页面标识（trim 后使用；**须与任务 rule_config.page 完全相等**，否则静默忽略；空白同样忽略）",
			example = "pages/goods/detail")
	public Object page;

	@Schema(
			description =
					"停留秒数（Number 或前导数字字符串；负数按 0 处理，超 int 上限截断；"
							+ "**须 ≥ 任务 rule_config.stay_seconds 才计入完成**）",
			example = "30")
	public Object stay_seconds;
}