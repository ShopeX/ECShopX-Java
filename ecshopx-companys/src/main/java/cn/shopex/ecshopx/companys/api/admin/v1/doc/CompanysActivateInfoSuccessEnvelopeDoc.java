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
 * 仅 OpenAPI 文档；获取激活信息成功信封，对应
 * {@code ApiResult.ok(CompanysActivateInfoService.getActivateInfo(companyId, request))}：
 * data 20 键（开源版固定值 + 运行环境信息；product_model 重复 put 不增键）。
 */
@Schema(name = "CompanysActivateInfoSuccessEnvelope")
public class CompanysActivateInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "激活与运行环境信息（20 键）")
	public CompanysActivateInfoDataDoc data;

	@Schema(name = "CompanysActivateInfoData")
	public static class CompanysActivateInfoDataDoc {

		@Schema(description = "公司 id（JWT 注入）", example = "1")
		public Long company_id;

		@Schema(
				description = "产品模式（companys.menu_type 映射：1 all / 2 b2c / 3 platform / 4 standard / 5 in_purchase；"
						+ "查无/NULL/0/未知值回落配置 common.product-model，缺省 platform）",
				example = "platform")
		public String product_model;

		@Schema(description = "授权有效标记（**字符串** \"true\"，开源版恒真）", example = "true")
		public String valid;

		@Schema(description = "授权有效标记（布尔，开源版恒 true）", example = "true")
		public Boolean is_valid;

		@Schema(description = "授权到期时间（Unix 秒；开源版固定 2037-01-01 00:00 系统时区）", example = "2114352000")
		public Long expired_at;

		@Schema(description = "版本说明（固定文案）", example = "ecshopX开源商业版本")
		public String desc;

		@Schema(description = "资源 id（固定 0；**键名拼写为 resouce_id**）", example = "0")
		public Integer resouce_id;

		@Schema(description = "授权来源（固定 opensource）", example = "opensource")
		public String source;

		@Schema(
				description = "H5 入口 URL（配置 common.h5-base-url 去首尾斜杠 + \"?company_id={id}\"；未配置时仅 \"?company_id={id}\"）",
				example = "https://h5.example.com?company_id=1")
		public String h5_url;

		@Schema(description = "到期提醒（距到期 <30 天才 true；固定 2037 到期 → 恒 false）", example = "false")
		public Boolean due_reminder;

		@Schema(
				description = "展示版本（license.gateway.version 优先，其次 info.app.version；"
						+ "构建期由 Maven 写成根 pom revision；均空或仍是未替换占位符时为 \"-\"）",
				example = "5.8.1")
		public String version;

		@Schema(description = "Java 运行时版本（System property java.version；缺失空串）", example = "17.0.10")
		public String java_runtime_version;

		@Schema(description = "操作系统名（System property os.name；缺失空串）", example = "Mac OS X")
		public String os;

		@Schema(description = "Web 容器信息（ServletContext.getServerInfo；缺失空串）", example = "Undertow - 2.3.10.Final")
		public String web_server;

		@Schema(description = "数据库版本（SELECT VERSION()；DB 异常未捕获 → HTTP 500）", example = "8.0.36")
		public String db_version;

		@Schema(description = "框架版本（**键名沿用 lumen_version**，实际为 Spring Boot 版本；缺失空串）", example = "3.5.0")
		public String lumen_version;

		@Schema(description = "应用 URL（环境变量 APP_URL，trim；未配置空串）", example = "https://shop.example.com")
		public String app_url;

		@Schema(
				description = "存储驱动（环境变量 DISK_DRIVER 优先，否则 ecshopx.storage.driver，再缺省 local）",
				example = "local")
		public String disk_driver;

		@Schema(description = "Redis 版本（INFO server 的 redis_version；异常/缺失静默归空串）", example = "7.2.4")
		public String redis_version;

		@Schema(description = "许可提示（恒 {show_expier_tip:0}）")
		public CompanysActivateInfoLicenseDoc license;
	}

	@Schema(name = "CompanysActivateInfoLicense")
	public static class CompanysActivateInfoLicenseDoc {

		@Schema(description = "是否显示授权到期提示（固定 0）", example = "0")
		public Integer show_expier_tip;
	}
}