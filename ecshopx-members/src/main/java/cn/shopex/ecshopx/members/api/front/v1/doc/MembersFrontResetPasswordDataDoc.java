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
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 手机重置密码成功 data（front MembersController.resetMemberPassword）。
 * 证据：{@code MemberAccountService.resetMemberPassword} → {@code getMemberInfo}——
 * mapMembersTable 29 键 + toMembersInfoApiMap 20 键（重叠 4：user_id/company_id/created/updated）= 45 键（**含 region_mobile**）+
 * requestFields/datapassRequestFields（**本端点恒 [] 空数组**，无数云 enhance/脱敏/等级富化）= 47 键；
 * updated 覆写为本次重置时间。键类型/描述同源 MembersFrontMemberInfoData（剔除 7 个 GET 详情富化键）。
 */
@Schema(name = "MembersFrontResetPasswordData", description = "重置密码后会员行（45 基础键含 region_mobile + 2 恒空数组键 = 47 键）")
public class MembersFrontResetPasswordDataDoc {

	@Schema(description = "会员 user_id", example = "1")
	public Long user_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "会员卡等级 ID", example = "1")
	public Long grade_id;

	@Schema(description = "手机号（DB 存储原样；本端点未脱敏）", example = "13800138000")
	public String mobile;

	@Schema(description = "手机国家码", example = "86")
	public String mobile_country_code;

	@Schema(description = "用户卡号", example = "")
	public String user_card_code;

	@Schema(description = "线下卡号", example = "")
	public String offline_card_code;

	@Schema(description = "邀请人 ID（缺省 0）", example = "0")
	public Long inviter_id;

	@Schema(description = "来源（缺省 default）", example = "default")
	public String source_from;

	@Schema(description = "来源 ID", example = "0")
	public Long source_id;

	@Schema(description = "监控 ID", example = "0")
	public Long monitor_id;

	@Schema(description = "最近来源 ID", example = "0")
	public Long latest_source_id;

	@Schema(description = "最近监控 ID", example = "0")
	public Long latest_monitor_id;

	@Schema(description = "公众号 appid", example = "")
	public String authorizer_appid;

	@Schema(description = "是否使用积分（boolean）", example = "false")
	public Boolean use_point;

	@Schema(description = "小程序 appid", example = "")
	public String wxa_appid;

	@Schema(description = "支付宝 appid", example = "")
	public String alipay_appid;

	@Schema(description = "创建时间（Unix 秒；缺省 0）", example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒；缺省 0）", example = "1700000000")
	public Long updated;

	@Schema(description = "是否禁用（boolean）", example = "false")
	public Boolean disabled;

	@Schema(description = "备注", example = "")
	public String remarks;

	@Schema(description = "第三方数据（JSON 字符串）", example = "")
	public String third_data;

	@Schema(description = "注册门店（**覆盖为门店名称字符串**；无门店 → 空串）", example = "总店")
	public String reg_distributor;

	@Schema(description = "注册导购", example = "")
	public String reg_salesperson;

	@Schema(description = "首购导购", example = "")
	public String fp_salesperson;

	@Schema(description = "是否有首购（boolean）", example = "false")
	public Boolean has_fp;

	@Schema(description = "是否成为好友（boolean）", example = "false")
	public Boolean is_become_friend;

	@Schema(description = "操作门店 ID（缺省 0）", example = "0")
	public Integer op_distributor;

	@Schema(description = "用户名/真实姓名（datapass 阻断时脱敏）", example = "张三")
	public String username;

	@Schema(description = "昵称", example = "张三")
	public String name;

	@Schema(description = "头像 URL", example = "")
	public String avatar;

	@Schema(description = "性别（库内 int；datapass 阻断时 0→\"-\"、其余脱敏字符串）", example = "1")
	public Object sex;

	@Schema(description = "生日（datapass 阻断时脱敏）", example = "1990-01-01")
	public String birthday;

	@Schema(description = "地址（datapass 阻断时脱敏）", example = "")
	public String address;

	@Schema(description = "邮箱", example = "")
	public String email;

	@Schema(description = "行业", example = "")
	public String industry;

	@Schema(description = "收入", example = "")
	public String income;

	@Schema(description = "学历", example = "")
	public String edu_background;

	@Schema(description = "爱好（解析为字符串数组）")
	public List<String> habbit;

	@Schema(description = "是否有消费（boolean）", example = "false")
	public Boolean have_consume;

	@Schema(description = "其他参数（库内 JSON 字符串；\"[]\"→[]、\"{}\"→{} 结构化；其余保留字符串）", example = "[]")
	public Object other_params;

	@Schema(description = "是否已获取微信信息（由 other_params 归一化推导）", example = "false")
	public Boolean isGetWxInfo;

	@Schema(description = "DM CRM 会员 ID", example = "")
	public String dm_member_id;

	@Schema(description = "DM CRM 卡号", example = "")
	public String dm_card_no;

	@Schema(description = "带区号手机号（本端点保留，未脱敏）", nullable = true)
	public String region_mobile;

	@Schema(description = "请求字段配置（**本端点恒 [] 空数组**，getMemberInfo 直出无 espier 配置加载）", example = "[]")
	public List<Object> requestFields;

	@Schema(description = "datapass 字段键（**本端点恒 [] 空数组**）", example = "[]")
	public List<Object> datapassRequestFields;
}
