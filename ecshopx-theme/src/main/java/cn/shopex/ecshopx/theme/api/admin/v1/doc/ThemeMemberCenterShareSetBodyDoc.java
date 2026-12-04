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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；设置会员中心分享请求体（**类型化 @FlexibleBody MemberCenterShareSetRequest DTO，4 键**，未知键忽略）。
 * share_title/share_description 控制器 trim 校验必填（缺失文案「缺少分享标题」/「缺少模板展示类型」——后者为历史命名，实为分享描述）；
 * **落库为原始值（未 trim）**；两图片键 null → 空串。company_id 取 Operator JWT。**upsert：每公司一行，存在则覆盖更新**。
 */
@Schema(name = "ThemeMemberCenterShareSetBody")
public class ThemeMemberCenterShareSetBodyDoc {

	@Schema(description = "分享标题（**必填非空**（trim 校验）；否则 422「缺少分享标题」；落库原始值）",
			example = "会员中心", requiredMode = Schema.RequiredMode.REQUIRED)
	public String share_title;

	@Schema(description = "分享描述（**必填非空**（trim 校验）；否则 422「缺少模板展示类型」（历史文案）；落库原始值）",
			example = "欢迎来到会员中心", requiredMode = Schema.RequiredMode.REQUIRED)
	public String share_description;

	@Schema(description = "小程序分享图 URL（可选；null → 空串）", example = "https://cdn.example.com/share/wx.png")
	public String share_pic_wechatapp;

	@Schema(description = "H5 分享图 URL（可选；null → 空串）", example = "https://cdn.example.com/share/h5.png")
	public String share_pic_h5;
}
