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
 * 仅 OpenAPI 文档；H5 会员详情 memberInfo（front GET /wxapp/member 命中分支）。
 * 基础：mapMembersTable 29 键 + toMembersInfoApiMap 21 键（重叠 5）= 45 键，**移除 region_mobile** = 44 键；
 * 富化：requestFields/datapassRequestFields（espier 字段配置）、数云 enhance 覆写 username/birthday/sex（失败不影响）、
 * is_employee/is_relative（员工购）、gradeInfo/nextGradeInfo（kaquan）、totalConsumption（分）、nickname/open_id/avatar/username 回退链、
 * mobile 及 requestFields.birthday/address/sex 脱敏（WxappMemberH5DataMasking）。
 * 基础键类型/描述复用同源 admin MembersMemberInfoRow（同一 mapper）。
 */
@Schema(name = "MembersFrontMemberInfoData", description = "H5 会员详情 memberInfo（44 基础键 + 9 富化键）")
public class MembersFrontMemberInfoDataDoc {

	@Schema(description = "会员 user_id", example = "1")
	public Long user_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "会员卡等级 ID", example = "1")
	public Long grade_id;

	@Schema(description = "手机号（datapass 阻断时脱敏）", example = "13800138000")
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

	@Schema(description = "请求字段配置（espier enrich；动态键=公司字段配置；birthday/address/sex 已脱敏）")
	public java.util.Map<String, Object> requestFields;

	@Schema(description = "datapass 字段键（mobile → 键数组；恒在）")
	public java.util.Map<String, Object> datapassRequestFields;

	@Schema(description = "是否员工购员工（布尔；employee-purchase port）", example = "false")
	public Boolean is_employee;

	@Schema(description = "是否活动/邀请关联亲属（布尔；activity_id 或 code 命中时判定）", example = "false")
	public Boolean is_relative;

	@Schema(description = "当前等级信息（14 键单行；grade_id 无效/查无 → null）", nullable = true,
			oneOf = {MembersFrontGradeInfoRowDoc.class})
	public Object gradeInfo;

	@Schema(description = "下一等级信息（**双形态**：17 键等级行（含 member_count）或 []（无下一等级）；getGradeListByCompanyId(true) 的下一行）",
			oneOf = {MembersFrontNextGradeRowDoc.class})
	public Object nextGradeInfo;

	@Schema(description = "累计消费（**分**，BigDecimal，Redis totalConsumption）", example = "10000")
	public java.math.BigDecimal totalConsumption;

	@Schema(description = "昵称（wechat_users.nickname → claims.nickname 覆盖；username 空时回填）", nullable = true)
	public String nickname;

	@Schema(description = "微信 open_id（取 claims，缺省空串）", example = "")
	public String open_id;
}
