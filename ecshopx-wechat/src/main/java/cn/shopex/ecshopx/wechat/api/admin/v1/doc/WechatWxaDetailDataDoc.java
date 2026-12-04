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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；授权小程序详情 data（恒 16 键）。来源 wechat_auth 本公司绑定行；
 * weapp：weapp 行 12 键子对象或空串（无行）；weappTemplate：模板元数据对象（含 domain 等，键随模板）或 ""（无模板）。
 * business_info JSON 解码（空白/非法 → null）。
 */
@Schema(name = "WechatWxaDetailData")
public class WechatWxaDetailDataDoc {

	@Schema(description = "小程序 appid", example = "wx1234567890abcdef")
	public String authorizer_appid;

	@Schema(description = "appsecret（直连有值）")
	public String authorizer_appsecret;

	@Schema(description = "自动发布（1/0）", example = "0")
	public Integer auto_publish;

	@Schema(description = "昵称", example = "示例小程序")
	public String nick_name;

	@Schema(description = "头像 URL", example = "https://wx.qlogo.cn/mmopen/demo/0")
	public String head_img;

	@Schema(description = "帐号类型（3 小程序）", example = "3")
	public Integer service_type_info;

	@Schema(description = "认证类型", example = "0")
	public Integer verify_type_info;

	@Schema(description = "账号介绍")
	public String signature;

	@Schema(description = "主体名称", example = "示例科技有限公司")
	public String principal_name;

	@Schema(description = "功能开通状况（JSON 解码；空白/非法 → null）", example = "{}")
	public Object business_info;

	@Schema(description = "二维码 URL")
	public String qrcode_url;

	@Schema(description = "操作者ID", example = "10")
	public Long operator_id;

	@Schema(description = "绑定状态（bind）", example = "bind")
	public String bind_status;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "weapp 行（12 键子对象）或空串（无行）",
			oneOf = {WechatWxaDetailWeappDoc.class, String.class})
	public Object weapp;

	@Schema(description = "模板元数据对象（键随模板，含 domain）或空串（无模板）", example = "{\"domain\":{\"requestdomain\":[\"https://api.example.com\"]}}")
	public Object weappTemplate;
}
