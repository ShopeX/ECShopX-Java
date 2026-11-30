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
 * 仅 OpenAPI 文档；模板详情成功信封，对应运行时 {@code ApiResult.ok(Object)}
 * （{@code AliyunsmsTemplateInfoService.getInfo}：命中本公司模板为 13 键（reason 空串归 null）；
 * id 缺失/非法/查无/跨公司时 data 为空数组 []。无多语言覆盖（与签名详情不同））。
 */
@Schema(name = "AliyunsmsTemplateInfoSuccessEnvelope")
public class AliyunsmsTemplateInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "模板详情（命中 13 键；查无为 []，见 empty example）")
	public AliyunsmsTemplateInfoDataDoc data;

	@Schema(name = "AliyunsmsTemplateInfoData")
	public static class AliyunsmsTemplateInfoDataDoc {

		@Schema(description = "模板 id", example = "1")
		public Long id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "模板名称", nullable = true, example = "注册验证码模板")
		public String template_name;

		@Schema(description = "模板类型（库值字符串）：0 验证码 / 1 短信通知 / 2 推广短信", nullable = true, example = "0")
		public String template_type;

		@Schema(description = "模板内容（含 ${变量} 占位）", nullable = true, example = "验证码：${code}，30分钟内有效，如非本人操作请忽略！")
		public String template_content;

		@Schema(description = "阿里云模板 code（云端申请返回）", nullable = true, example = "SMS_123456")
		public String template_code;

		@Schema(description = "申请说明", nullable = true, example = "用于会员注册验证码短信")
		public String remark;

		@Schema(description = "短信场景 id", nullable = true, example = "1")
		public Integer scene_id;

		@Schema(description = "审核状态：0 审核中 / 1 审核通过 / 2 审核失败", nullable = true, example = "1")
		public String status;

		@Schema(description = "审核备注（空串归 null）", nullable = true)
		public String reason;

		@Schema(description = "关联签名名称", nullable = true, example = "示例签名")
		public String related_sign_name;

		@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", nullable = true)
		public Integer updated;
	}
}
