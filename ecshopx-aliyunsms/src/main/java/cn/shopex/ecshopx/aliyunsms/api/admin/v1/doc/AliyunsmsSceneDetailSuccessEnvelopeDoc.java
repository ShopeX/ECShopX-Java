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
 * 仅 OpenAPI 文档；模板页场景明细成功信封，对应运行时 {@code ApiResult.ok(Map)}。
 * data 两形态：命中本公司场景为 10 键（variables JSON 解析，空/"0"/非法归 null）；
 * 查无/跨公司（ECX-10930）为占位 {default_template:null,variables:null}。
 */
@Schema(name = "AliyunsmsSceneDetailSuccessEnvelope")
public class AliyunsmsSceneDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "场景明细（命中 10 键；查无/跨公司为占位 2 键 null，见 placeholder example）")
	public AliyunsmsSceneDetailDataDoc data;

	@Schema(name = "AliyunsmsSceneDetailData")
	public static class AliyunsmsSceneDetailDataDoc {

		@Schema(description = "场景 id（仅命中形态存在）", example = "1")
		public Long id;

		@Schema(description = "公司 id（仅命中形态存在）", example = "1")
		public Long company_id;

		@Schema(description = "场景名称", example = "短信验证码")
		public String scene_name;

		@Schema(description = "场景 title（场景标识串）", example = "verification_code")
		public String scene_title;

		@Schema(description = "状态：enabled 启用 / disabled 禁用", example = "disabled")
		public String status;

		@Schema(description = "短信类型：0 验证码 / 1 短信通知 / 2 推广短信 / 3 国际/港澳台消息", example = "0")
		public String template_type;

		@Schema(
				description = "默认模板（含 ${变量} 占位；查无/跨公司占位形态为 null）",
				example = "验证码：${验证码}，30分钟内有效，如非本人操作请忽略！")
		public String default_template;

		@Schema(
				description =
						"模板变量（库内 JSON 解析：数组元素 {var_name,var_title,rule}，见 AliyunsmsSceneVariable；"
								+ "空/\"0\"/解析失败/占位形态为 null）",
				example = "[{\"var_name\":\"code\",\"var_title\":\"验证码\",\"rule\":\"numberCaptcha\"}]")
		public Object variables;

		@Schema(description = "创建时间（Unix 秒；仅命中形态存在）", example = "1785515114")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；仅命中形态存在）", example = "1785515114")
		public Integer updated;
	}
}