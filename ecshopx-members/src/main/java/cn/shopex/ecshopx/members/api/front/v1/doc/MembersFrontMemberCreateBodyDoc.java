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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 注册会员入参（front MembersController.creatMember，@FlexibleBody Map）。
 * 合并：query 铺底 → body 覆盖 → Origin 覆写 origin → company_id 拦截器属性覆写 → claims putIfAbsent 补
 * （user_id/unionid/open_id/wxapp_appid/wxa_appid/woa_appid/authorizer_appid/api_from/auth_type/sex/avatar/inviter_id/source_from）；
 * user_name → username 别名回填。键集=WxappMemberCreatMemberService + creatMemberForH5Post 实际读取键（36 键）。
 * 白名单开启且手机号不在白名单 → 422 whitelist_tips（缺省 登录失败，手机号不在白名单内！）。
 */
@Schema(name = "MembersFrontMemberCreateBody", description = "注册会员入参（36 键；mobile/user_type 必填）")
public class MembersFrontMemberCreateBodyDoc {

	@Schema(description = "手机号（必填；^1[3456789][0-9]{9}$；h5 手机注册被占用（非导入会员）→ 422 该手机号已被占用）", requiredMode = Schema.RequiredMode.REQUIRED)
	public String mobile;

	@Schema(description = "用户类型（必填非空 → 否则 422 用户类型不能为空）", requiredMode = Schema.RequiredMode.REQUIRED)
	public String user_type;

	@Schema(description = "密码（h5 手机注册分支必填非空非 0；已有会员时非空则重置密码）")
	public String password;

	@Schema(description = "短信验证码（h5 手机注册必填；**服务端 checkSmsVcode 校验失败分支已注释停用**，非 h5 分支同样不拦截）")
	public String vcode;

	@Schema(description = "验证码场景（缺省 sign；透传 checkSmsVcode）")
	public String check_type;

	@Schema(description = "注册方式（wxapp=微信标识注册（unionid/open_id 至少一且 wechat_users 命中，否则 422 请确认您的信息是否正确）；缺省/其他=手机号注册）")
	public String auth_type;

	@Schema(description = "来源（缺省 h5app（claims 可覆写）；h5app 且非 wxapp → 注册后自动登录返回 token）")
	public String api_from;

	@Schema(description = "微信 unionid（wxapp 分支；claims putIfAbsent 补）")
	public String unionid;

	@Schema(description = "微信 open_id（wxapp 分支；claims open_id/openid 补）")
	public String open_id;

	@Schema(description = "邀请人 user_id（真值且会员存在 → inviter_id；优先于 puid）")
	public Object uid;

	@Schema(description = "邀请人 user_id 别名（uid 无效时读取）")
	public Object puid;

	@Schema(description = "邀请人 ID（uid/puid 均未命中时保留；wxapp 分支缺省回退 wechat_users.inviter_id）")
	public Object inviter_id;

	@Schema(description = "用户名（user_name 别名：username 缺失时 trim 回填）")
	public String username;

	@Schema(description = "用户名别名（username 缺失时生效）")
	public String user_name;

	@Schema(description = "性别（claims 补，缺省 0）")
	public Object sex;

	@Schema(description = "头像（claims.headimgurl 补）")
	public String avatar;

	@Schema(description = "来源 ID（数字串归一，缺省 0；同步 latest_source_id）")
	public Object source_id;

	@Schema(description = "监控 ID（数字串归一，缺省 0；同步 latest_monitor_id）")
	public Object monitor_id;

	@Schema(description = "来源标记（缺省 default；wxapp 分支回退 wechat_users.source_from）")
	public String source_from;

	@Schema(description = "注册店铺 ID")
	public Object distributor_id;

	@Schema(description = "导购 ID")
	public Object salesperson_id;

	@Schema(description = "导购企微 userid")
	public String work_userid;

	@Schema(description = "注册店铺（写入 members）")
	public Object reg_distributor;

	@Schema(description = "注册导购（写入 members）")
	public Object reg_salesperson;

	@Schema(description = "操作店铺（写入 members）")
	public Object op_distributor;

	@Schema(description = "备注（写入 members）")
	public String remarks;

	@Schema(description = "第三方数据（写入 members）")
	public String third_data;

	@Schema(description = "手机区号")
	public String mobile_country_code;

	@Schema(description = "小程序 appid（claims 补；写 wxa_appid 链）")
	public String wxapp_appid;

	@Schema(description = "小程序 appid（claims 补）")
	public String wxa_appid;

	@Schema(description = "公众号 appid（claims 补）")
	public String woa_appid;

	@Schema(description = "公众号 appid（claims 补）")
	public String authorizer_appid;

	@Schema(description = "支付宝 appid")
	public String alipay_appid;

	@Schema(description = "支付宝用户 ID")
	public String alipay_user_id;

	@Schema(description = "渠道（写入关联）")
	public String channel;

	@Schema(description = "强制密码开关（数字解析）")
	public Object force_password;
}
