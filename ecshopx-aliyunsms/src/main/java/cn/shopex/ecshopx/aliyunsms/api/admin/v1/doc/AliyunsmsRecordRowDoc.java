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
 * 仅 OpenAPI 文档；短信发送记录列表行（{@code AliyunsmsRecordListService.getList}：
 * 8 固定键 + 条件 scene_id/scene_name（记录有场景才输出，scene_name 还需场景名查得到））。
 * mobile 解密为明文输出；DataPass 屏蔽态由控制器脱敏。
 */
@Schema(name = "AliyunsmsRecordRow", description = "短信发送记录行（8 固定键 + 条件 scene_id/scene_name）")
public class AliyunsmsRecordRowDoc {

	@Schema(description = "记录 id（字符串化）", example = "1")
	public String id;

	@Schema(description = "公司 id", nullable = true, example = "1")
	public Long company_id;

	@Schema(description = "手机号（解密明文；屏蔽态脱敏为 138******00）", nullable = true, example = "13800138000")
	public String mobile;

	@Schema(description = "场景 id（条件键：记录关联场景才出现）", example = "1")
	public Integer scene_id;

	@Schema(description = "模板 code", nullable = true, example = "SMS_123456")
	public String template_code;

	@Schema(description = "短信类型：0 验证码 / 1 短信通知 / 2 推广短信", nullable = true, example = "0")
	public String template_type;

	@Schema(description = "短信内容", nullable = true, example = "您的验证码为123456，5分钟内有效。")
	public String sms_content;

	@Schema(description = "发送状态：1 发送中 / 2 发送失败 / 3 发送成功", nullable = true, example = "3")
	public String status;

	@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer created;

	@Schema(description = "场景名称（条件键：scene_id 存在且场景名查得到才出现）", example = "注册验证码")
	public String scene_name;
}