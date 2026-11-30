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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存小程序分享参数设置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SettingController.saveShareParametersSetting}（query 首个非空白值 + body 覆盖）→
 * {@code ShareParametersSettingRedisService.save}（:68-82）：仅读 distributor_param_status 一键，
 * {@code Boolean.TRUE.equals(raw)} 归一——**仅 Boolean true → true，字符串 "true"/数值/null/缺失一律 false**；
 * 其余键忽略。整键覆盖写 Redis ShareParametersSetting:{companyId}；序列化/写异常吞掉仍返回成功。
 */
@Schema(
		name = "CompanysShareParametersSettingSaveBody",
		description = "保存小程序分享参数设置请求体（仅 distributor_param_status 一键生效，其余键忽略；"
				+ "query 与 body 同名键 body 优先）")
public class CompanysShareParametersSettingSaveBodyDoc {

	@Schema(
			description = "分销参数开关（可选；任意类型入参，Boolean.TRUE.equals 归一："
					+ "仅 Boolean true → true，字符串 \"true\"/数值/null/缺失一律 false）",
			example = "true")
	public Object distributor_param_status;
}