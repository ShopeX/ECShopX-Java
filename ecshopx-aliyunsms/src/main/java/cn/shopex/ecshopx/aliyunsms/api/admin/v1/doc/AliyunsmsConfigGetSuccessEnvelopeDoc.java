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
 * 仅 OpenAPI 文档；阿里云短信基础配置成功信封，对应运行时 {@code ApiResult.ok(Map)}
 * （{@code AliyunsmsSettingConfigService.getConfigAggregate}：已配置 AccessKey 6 键 / 未配置仅
 * accesskey_id/accesskey_secret 空串 2 键，恒追加 scene_num/sign_num/template_num/status 4 键）。
 */
@Schema(name = "AliyunsmsConfigGetSuccessEnvelope")
public class AliyunsmsConfigGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "基础配置聚合（已配置 10 键；未配置 6 键，见 default example）")
	public AliyunsmsConfigGetDataDoc data;

	@Schema(name = "AliyunsmsConfigGetData")
	public static class AliyunsmsConfigGetDataDoc {

		@Schema(description = "AccessKey 记录 id（仅已配置形态存在）", example = "1")
		public Long id;

		@Schema(description = "公司 id（仅已配置形态存在）", example = "1")
		public Long company_id;

		@Schema(
				description = "阿里云 AccessKey ID（敏感字段原样返回；示例为占位演示值；未配置空串）",
				example = "LTAI-demo-accesskey-id")
		public String accesskey_id;

		@Schema(
				description = "阿里云 AccessKey Secret（敏感字段原样返回；示例为占位演示值，勿在任何环境使用；未配置空串）",
				example = "demo-accesskey-secret-do-not-use")
		public String accesskey_secret;

		@Schema(description = "创建时间（Unix 秒；仅已配置形态存在）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；仅已配置形态存在）", example = "1700000000")
		public Integer updated;

		@Schema(description = "短信场景总数（本公司 scene 计数）", example = "3")
		public Long scene_num;

		@Schema(description = "已通过签名数（status=1）", example = "1")
		public Long sign_num;

		@Schema(description = "已通过模板数（status=1）", example = "2")
		public Long template_num;

		@Schema(
				description = "短信开关（Redis aliyunsms:status: 哈希 sha1(company_id) 字段 ==\"true\" 才为 true；未设置 false）",
				example = "true")
		public Boolean status;
	}
}