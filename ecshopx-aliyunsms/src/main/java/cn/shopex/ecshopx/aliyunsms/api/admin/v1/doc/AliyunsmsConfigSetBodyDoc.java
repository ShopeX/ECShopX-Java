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
 * 仅 OpenAPI 文档；保存阿里云短信基础配置请求体（{@code SettingController.setConfig} 消费的 2 键）。
 * Content-Type 含 application/json 时 query/form 与 body 合并（body 优先）；否则仅取 body。
 * company_id 取自 Operator JWT。
 */
@Schema(name = "AliyunsmsConfigSetBody", description = "保存基础配置入参（2 键全必填）")
public class AliyunsmsConfigSetBodyDoc {

	@Schema(
			description = "阿里云 AccessKey ID（必填；trim 后空白报「请输入Accesskey ID」；示例为占位演示值）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "LTAI-demo-accesskey-id")
	public String accesskey_id;

	@Schema(
			description = "阿里云 AccessKey Secret（必填；trim 后空白报「请输入Accesskey secret」；示例为占位演示值，勿在任何环境使用）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "demo-accesskey-secret-do-not-use")
	public String accesskey_secret;
}