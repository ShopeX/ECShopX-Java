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
 * 仅 OpenAPI 文档；编辑群发任务请求体（{@code TaskController.modifyTask} 消费的 5 键）。
 * Content-Type 含 application/json 时 query/form 与 body 合并（body 优先）；否则仅取 body。
 * 仅已撤销（status=4）任务可编辑，编辑后重置为等待中重新排队；不支持修改目标会员名单。
 */
@Schema(name = "AliyunsmsTaskModifyBody", description = "编辑群发任务入参（5 键全必填；仅已撤销任务可编辑）")
public class AliyunsmsTaskModifyBodyDoc {

	@Schema(
			description = "任务 id（必填正整数；缺失/非法/≤0 报「id必填」；须本公司已撤销（status=4）任务，否则「已撤销的任务才能编辑」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object id;

	@Schema(
			description = "任务名称（键必填「缺少必填字段: task_name」；trim 后非空「任务名称必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "会员日推广")
	public String task_name;

	@Schema(
			description = "签名 id（必填整数 ≥1：缺失/非法「签名必填」、<1「签名id必须是大于等于1的整数」；须本公司已通过签名，否则「签名无效」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object sign_id;

	@Schema(
			description = "模板 id（必填整数 ≥1：缺失/非法「模板必填」、<1「模板id必须是大于等于1的整数」；须本公司已通过推广类（template_type=2）模板，否则「模板无效」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object template_id;

	@Schema(
			description =
					"定时发送时间（可选；毫秒时间戳去尾 3 位转秒；缺失/null/false/0/\"0\"/空串按当前时间；"
							+ "去尾后非整数报「发送时间格式错误」；早于当前报「定时发送时间不能小于当前时间」）",
			example = "1700000000000")
	public Object send_at;
}