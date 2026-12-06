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
 * 仅 OpenAPI 文档；H5 绑定会员入参（front MembersController.bindMember，@FlexibleBody Map）。
 * 合并：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin（H5LoginRequestAssembler.merge）→
 * **company_id 由拦截器租户属性覆写（客户端传值无效）**。
 * 键集=WxappMemberBindTxService（validateParams/bindInTransaction/bindSocialMember 读取 8 键）+
 * MemberAccountService.createMemberForWxappBind requestExtras（9 键，仅微信分支新建会员时读取）。
 * 分支：user_type ∈ apple/google/facebook/line（SocialTrustLoginTypes，大小写不敏感）→ 海外社交分支；
 * 其他/缺省 → 微信 union_id 绑定分支（wechat_users 须命中，否则 422 用户的微信信息有误！）。
 */
@Schema(name = "MembersFrontBindBody", description = "绑定会员入参（17 键；username/union_id 必填；password 与 check_type+vcode 二选一）")
public class MembersFrontBindBodyDoc {

	@Schema(description = "手机号（必填；trim 后 ^1[3456789][0-9]{9}$；缺失 → 422 手机号必填！；格式错 → 422 手机号格式有误！）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "13800138000")
	public String username;

	@Schema(description = "微信 unionid / 社交账号 unionid（必填非空，否则 422 参数有误！；微信分支按 company_id+unionid 查 wechat_users，未命中 → 422 用户的微信信息有误！）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "union-test")
	public String union_id;

	@Schema(description = "密码（可选；非空时须同时匹配 ^[a-zA-Z0-9]+$ 与 ^\\d{6,16}$ → **实际仅接受 6–16 位纯数字**，违反 → 422 validation.alpha_num / validation.digits_between；"
			+ "已有会员且密码非空须匹配存储密码，否则 422 用户名或密码错误（社交分支：账号或密码错误）；password 缺省时 check_type+vcode 必填）",
			example = "12345678")
	public String password;

	@Schema(description = "短信验证码场景（password 缺省时必填，否则 422 短信验证码必填！；非空即校验 Redis member-{check_type}:company{id}:{手机号}，"
			+ "发送侧场景枚举 sign/forgot_password/login/update/merchant_login（WxappMemberSmsCodeSendService.CODE_TYPES）；不匹配 → 422 短信验证码错误（社交分支文案带！）；命中删 key 一次性）",
			example = "login")
	public String check_type;

	@Schema(description = "短信验证码（password 缺省时必填；发送侧为 6 位数字，TTL 300 秒；与 check_type 组成 Redis key 精确匹配）", example = "123456")
	public String vcode;

	@Schema(description = "用户类型（可选；apple/google/facebook/line（trim+小写比较）→ 海外社交信任登录分支：不查 wechat_users，新会员直接建号并写平台关联；其他值/缺省 → 微信绑定分支）",
			example = "apple")
	public String user_type;

	@Schema(description = "昵称（仅社交分支新建会员时读取，写入 members_info.username；缺省空串）")
	public String nickname;

	@Schema(description = "头像 URL（仅社交分支新建会员时读取，写入 members_info.avatar；缺省空串）")
	public String avatar;

	@Schema(description = "小程序 appid（仅微信分支新建会员；非空写入 members.wxa_appid；缺省空串）")
	public String wxa_appid;

	@Schema(description = "邀请人 ID（仅微信分支新建会员；数字解析（Number/数字串），>0 写入 members.inviter_id；缺省/非法 → 0 不写）")
	public Object inviter_id;

	@Schema(description = "来源 ID（仅微信分支新建会员；数字解析，>0 写入 members.source_id；缺省 0）")
	public Object source_id;

	@Schema(description = "监控 ID（仅微信分支新建会员；数字解析，>0 写入 members.monitor_id；缺省 0）")
	public Object monitor_id;

	@Schema(description = "最近来源 ID（仅微信分支新建会员；数字解析，>0 写入 members.latest_source_id；缺省 0）")
	public Object latest_source_id;

	@Schema(description = "最近监控 ID（仅微信分支新建会员；数字解析，>0 写入 members.latest_monitor_id；缺省 0）")
	public Object latest_monitor_id;

	@Schema(description = "注册店铺 ID（仅微信分支新建会员；非空且数字 >0 时进入建号成功异步事件 distributor_id；不写 members 表；缺省 0）")
	public Object distributor_id;

	@Schema(description = "导购 ID（仅微信分支新建会员；数字解析进入建号成功异步事件 salesperson_id；不写 members 表；缺省 0）")
	public Object salesperson_id;

	@Schema(description = "会员任务 ID（仅微信分支新建会员；数字解析进入建号成功异步事件 member_task_id；缺省 0）")
	public Object member_task_id;
}
