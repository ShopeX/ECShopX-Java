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
 * 仅 OpenAPI 文档；回调绑定授权成功行（toResponseMap：17 恒有键 + updated_at 条件键 + created_at 条件键（仅新插入）+ authorizer_appid 恒有，最多 20 键）。
 * business_info/miniprograminfo 为 **JSON 文本字符串原样**（与查询接口的解码对象不同）；时间 yyyy-MM-dd HH:mm:ss。
 */
@Schema(name = "WechatBindRow")
public class WechatBindRowDoc {

	@Schema(description = "授权刷新令牌", example = "refresh-token-demo")
	public String authorizer_refresh_token;

	@Schema(description = "昵称", example = "示例公众号")
	public String nick_name;

	@Schema(description = "原始 ID（可 null）", example = "gh_demo12345678")
	public String user_name;

	@Schema(description = "微信号（可 null）", example = "demo-wechat-id")
	public String alias;

	@Schema(description = "二维码 URL（可 null）", example = "https://mp.weixin.qq.com/cgi-bin/showqrcode?ticket=demo")
	public String qrcode_url;

	@Schema(description = "头像 URL（可 null）", example = "https://wx.qlogo.cn/mmopen/demo/0")
	public String head_img;

	@Schema(description = "帐号类型（2 服务号/3 小程序）", example = "2")
	public Integer service_type_info;

	@Schema(description = "认证类型（缺省 -1；-1 已被拦截不会成功）", example = "0")
	public Integer verify_type_info;

	@Schema(description = "功能开通状况（**JSON 文本字符串原样**，可 null）", example = "{\"open_store\":0,\"open_scan\":0,\"open_pay\":1,\"open_card\":0,\"open_shake\":0}")
	public String business_info;

	@Schema(description = "主体名称（可 null；「个人」已被拦截）", example = "示例科技有限公司")
	public String principal_name;

	@Schema(description = "账号介绍（可 null）")
	public String signature;

	@Schema(description = "授权权限集（逗号分隔字符串，可 null）", example = "1,2,7")
	public String func_info;

	@Schema(description = "小程序配置（**JSON 文本字符串原样**，非小程序 null）")
	public String miniprograminfo;

	@Schema(description = "appsecret（第三方授权模式 null）")
	public String authorizer_appsecret;

	@Schema(description = "绑定状态（成功恒 bind）", example = "bind")
	public String bind_status;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "操作者ID", example = "10")
	public Long operator_id;

	@Schema(description = "更新时间（条件键：非 null 才输出；yyyy-MM-dd HH:mm:ss）", example = "2026-12-04 12:00:00")
	public String updated_at;

	@Schema(description = "创建时间（**条件键：仅新插入**；yyyy-MM-dd HH:mm:ss）", example = "2026-12-04 12:00:00")
	public String created_at;

	@Schema(description = "授权方 appid（恒有，最后输出）", example = "wx1234567890abcdef")
	public String authorizer_appid;
}
