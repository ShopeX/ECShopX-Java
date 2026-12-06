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
 * 仅 OpenAPI 文档；H5 更新会员入参（front MembersController.updateMember，@FlexibleBody Map **仅 body**）。
 * 证据：stripMaskedFields 剔除脱敏回传（birthday 含星号日期掩码/address 含六星掩码/sex 含星号或横杠）→ remove company_id/mobile →
 * 空 → 422 请填写数据!；字段配置 lazy 校验（仅开启+可编辑字段；必填/格式文案可配 alert_*_message，缺省 请填写该字段/格式不正确）。
 * 自定义字段（is_default=0 配置键）收进 other_params.custom_data。**custom_data 动态键=公司字段配置**（键名运行时决定，不在此臆造）。
 * query 独立键：country/province/city/language（wechat_users 资料补丁）、isGetWxInfo 兜底。
 */
@Schema(name = "MembersFrontMemberUpdateBody", description = "更新会员入参（14 键；至少一项有效）")
public class MembersFrontMemberUpdateBodyDoc {

	@Schema(description = "用户名（有效值才更新；同步 wechat_users.nickname（claims 有 unionid+open_id 时））")
	public String username;

	@Schema(description = "真实姓名")
	public String name;

	@Schema(description = "头像（同步 wechat_users.headimgurl）")
	public String avatar;

	@Schema(description = "性别（**含 * 或 - 的脱敏回传值被剔除不更新**）")
	public Object sex;

	@Schema(description = "生日（**含 ****-*-* 脱敏回传值被剔除**；格式按字段配置校验）")
	public String birthday;

	@Schema(description = "地址（**含 ****** 脱敏回传值被剔除**）")
	public String address;

	@Schema(description = "邮箱")
	public String email;

	@Schema(description = "行业")
	public String industry;

	@Schema(description = "收入")
	public String income;

	@Schema(description = "学历")
	public String edu_background;

	@Schema(description = "爱好（数组/JSON 串）")
	public Object habbit;

	@Schema(description = "是否有消费")
	public Object have_consume;

	@Schema(description = "其他参数（**服务端以 custom_data+isGetWxInfo 重建覆写**，客户端传值不直接生效）")
	public Object other_params;

	@Schema(description = "已获取微信信息标记（body 优先，缺省读同名 query；宽松真值；写入 other_params.isGetWxInfo）")
	public Object isGetWxInfo;
}
