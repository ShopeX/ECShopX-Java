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
 * 仅 OpenAPI 文档；会员中心分享行（ThemeMemberCenterShareColumnNamesDataMapper，**恒 8 键**；获取/设置共用）。
 * 每公司至多一行（company_id 唯一查询）。
 */
@Schema(name = "ThemeMemberCenterShareRow")
public class ThemeMemberCenterShareRowDoc {

	@Schema(description = "分享配置ID", example = "1")
	public Long theme_member_center_share_id;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "分享标题", example = "会员中心")
	public String share_title;

	@Schema(description = "分享描述（设置端校验文案称「模板展示类型」，实为描述文本）", example = "欢迎来到会员中心")
	public String share_description;

	@Schema(description = "小程序分享图 URL（null → 空串）", example = "https://cdn.example.com/share/wx.png")
	public String share_pic_wechatapp;

	@Schema(description = "H5 分享图 URL（null → 空串）", example = "https://cdn.example.com/share/h5.png")
	public String share_pic_h5;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1764892800")
	public Integer updated;
}
