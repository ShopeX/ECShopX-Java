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
 * 仅 OpenAPI 文档；添加群发任务请求体（{@code TaskController.addTask} 消费的 5 键 + 别名 user_id[]）。
 * Content-Type 含 application/json 时 query/form 与 body 合并（body 优先）；否则仅取 body。
 * 注意：JSON body 中字面键 "user_id[]" 不会被读取（合并仅识别 user_id）；数组形态请直接用 user_id 数组，
 * user_id[] 仅在 query/form 通道生效。
 */
@Schema(name = "AliyunsmsTaskAddBody", description = "添加群发任务入参（5 键；user_id[] 为 query/form 别名）")
public class AliyunsmsTaskAddBodyDoc {

	@Schema(
			description = "任务名称（键必填「缺少必填字段: task_name」；trim 后非空「任务名称必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "会员日推广")
	public String task_name;

	@Schema(
			description = "签名 id（必填整数 ≥1：缺失/非法「签名必填」、<1「签名id必须是大于等于1的整数」；须本公司已通过（status=1）签名，否则「签名无效」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object sign_id;

	@Schema(
			description =
					"模板 id（必填整数 ≥1：缺失/非法「模板必填」、<1「模板id必须是大于等于1的整数」；"
							+ "须本公司已通过（status=1）且推广类（template_type=2）模板，否则「模板无效」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object template_id;

	@Schema(
			description =
					"定时发送时间（可选；**毫秒时间戳**——服务端去掉末 3 位转秒；缺失/null/false/0/\"0\"/空串按当前时间立即发送；"
							+ "去尾后非整数报「发送时间格式错误」；早于当前时间报「定时发送时间不能小于当前时间」）",
			example = "1700000000000")
	public Object send_at;

	@Schema(
			description =
					"目标会员 id（可选；单值/数组均可，一层嵌套数组会展平；null/空/0/false/\"0\" 视为全员——"
							+ "取本公司全部会员；对象/深层嵌套报「参数格式错误」；元素非整数抛 NumberFormatException → HTTP 500。"
							+ "按每 1000 人拆分为多条任务行。query/form 通道另支持别名 user_id[]，仅本键未出现时生效）",
			example = "[5,6]")
	public Object user_id;
}