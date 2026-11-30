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
 * 仅 OpenAPI 文档；创建外部小程序配置成功信封，对应
 * {@code ApiResult.ok(WxExternalConfigCreateService.create(...))}（:80-89）：
 * data 恒 7 键；wx_external_config_id/company_id 为**字符串**；
 * created_at/updated_at 为 Carbon 风格嵌套对象（date/timezone_type/timezone，:96-117）。
 * 副作用：wx_external_config 行插入（created_at/updated_at 服务端当前时间）。
 */
@Schema(name = "CompanysWxExternalConfigCreateSuccessEnvelope")
public class CompanysWxExternalConfigCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建配置回显（恒 7 键）")
	public CompanysWxExternalConfigCreateDataDoc data;

	@Schema(name = "CompanysWxExternalConfigCreateData")
	public static class CompanysWxExternalConfigCreateDataDoc {

		@Schema(description = "配置 id（**字符串**；自增 id 回填，null 时输出 null）", example = "1")
		public String wx_external_config_id;

		@Schema(description = "公司 id（**字符串**）", example = "100")
		public String company_id;

		@Schema(description = "小程序 APPID", example = "wx1234567890abcdef")
		public String app_id;

		@Schema(description = "小程序名称", example = "示例小程序")
		public String app_name;

		@Schema(description = "描述（缺失归空串）", example = "外部小程序描述")
		public String app_desc;

		@Schema(description = "创建时间（Carbon 风格嵌套对象）")
		public CompanysWxExternalConfigCarbonDateTimeDoc created_at;

		@Schema(description = "更新时间（Carbon 风格嵌套对象）")
		public CompanysWxExternalConfigCarbonDateTimeDoc updated_at;
	}

	@Schema(
			name = "CompanysWxExternalConfigCarbonDateTime",
			description = "Carbon 风格时间对象（避免 LocalDateTime 直接序列化失败；恒 3 键）")
	public static class CompanysWxExternalConfigCarbonDateTimeDoc {

		@Schema(description = "日期时间串（yyyy-MM-dd HH:mm:ss.SSSSSS，微秒精度）",
				example = "2026-01-01 12:00:00.000000")
		public String date;

		@Schema(description = "时区类型（固定 3）", example = "3")
		public Integer timezone_type;

		@Schema(description = "时区（固定 PRC）", example = "PRC")
		public String timezone;
	}
}