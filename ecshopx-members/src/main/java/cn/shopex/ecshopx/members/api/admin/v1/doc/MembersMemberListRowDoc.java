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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；会员列表行（46 基础键 + 12 富化/条件键 = 58 schema 键）。
 * 证据：{@code AdminMemberGetMemberListService}（:73-120 ADMIN_MEMBER_LIST_BASE_ROW_KEYS 46 键保证存在）+
 * {@code MembersMapper.xml selectMemberListForAdmin}（:162-227，members+members_info+wechat assoc；shop_id 过滤时追加 shop_id/store_name 列）+
 * {@code MemberAdminListJdbcMapSnakeCase.normalizeTopLevelKeys}（camel→snake）+ decryptMemberRows（mobile/username 解密）+
 * mergeVipGradeLabelsIntoRows（vip_grade：有效 rel 优先 svip，否则首个 vip_type；无 label 移除该键）+
 * nickname（wechat_nickname 过滤时取微信昵称，否则恒 ""）+ applyLocalTags（tagList）+ applyChiefFlagsAndStoreInfo（is_chief 0/1）+
 * applyOemShuyunExtensions（仅 common.oem-shuyun=true：is_can_changepid/promoter_info）+ mergeCrmTagsIntoRows（crm 开启时 tagList 追加 CRM 动态键行，tag_id="crm"）+
 * enrichMemberInfoList（requestFields/datapassRequestFields）+ applyBindSalespersonBatch（salesperson_info 透传营销中心）+
 * applyDistributorDisplayFields（reg_distributor_name/maintain_store）+ applyHabbitAndMasking（habbit 解析；datapass 阻断脱敏 mobile/username/inviter）+
 * inviter（datapass_block=0 时邀请人手机号或 "-"）。
 * 末尾 stripAdminListHiddenKeys 移除 headimgurl/is_had_vip/is_open/is_vip/other_params（**不输出**）。
 */
@Schema(name = "MembersMemberListRow")
public class MembersMemberListRowDoc {

	@Schema(description = "会员 user_id", example = "1001")
	public Long user_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "会员卡等级 ID", example = "1")
	public Long grade_id;

	@Schema(description = "手机号（解密原值；datapass 阻断时脱敏 前3+******+后段）", example = "13800138000")
	public String mobile;

	@Schema(description = "用户卡号", example = "")
	public String user_card_code;

	@Schema(description = "公众号 appid", example = "")
	public String authorizer_appid;

	@Schema(description = "小程序 appid", example = "")
	public String wxa_appid;

	@Schema(description = "来源 ID", example = "0")
	public Long source_id;

	@Schema(description = "监控 ID", example = "0")
	public Long monitor_id;

	@Schema(description = "最近来源 ID", example = "0")
	public Long latest_source_id;

	@Schema(description = "最近监控 ID", example = "0")
	public Long latest_monitor_id;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Long updated;

	@Schema(description = "创建年", example = "2023")
	public Integer created_year;

	@Schema(description = "创建月", example = "11")
	public Integer created_month;

	@Schema(description = "创建日", example = "15")
	public Integer created_day;

	@Schema(description = "线下卡号", example = "")
	public String offline_card_code;

	@Schema(description = "邀请人 ID（缺省 0）", example = "0")
	public Long inviter_id;

	@Schema(description = "来源（缺省 default）", example = "default")
	public String source_from;

	@Schema(description = "密码（库内原值）", example = "")
	public String password;

	@Schema(description = "是否禁用（boolean）", example = "false")
	public Boolean disabled;

	@Schema(description = "是否使用积分（boolean）", example = "false")
	public Boolean use_point;

	@Schema(description = "备注", example = "")
	public String remarks;

	@Schema(description = "第三方数据（JSON 字符串）", example = "")
	public String third_data;

	@Schema(description = "地区手机号", example = "")
	public String region_mobile;

	@Schema(description = "手机国家码", example = "86")
	public String mobile_country_code;

	@Schema(description = "注册门店 ID（原始 int；名称见 reg_distributor_name）", example = "0")
	public Integer reg_distributor;

	@Schema(description = "注册导购", example = "")
	public String reg_salesperson;

	@Schema(description = "首购导购", example = "")
	public String fp_salesperson;

	@Schema(description = "是否有首购（boolean）", example = "false")
	public Boolean has_fp;

	@Schema(description = "操作门店 ID（原始 int；名称见 maintain_store）", example = "0")
	public Integer op_distributor;

	@Schema(description = "用户名/真实姓名（解密原值；datapass 阻断时脱敏 *…+末字）", example = "张三")
	public String username;

	@Schema(description = "昵称/姓名", example = "张三")
	public String name;

	@Schema(description = "性别（库内 int）", example = "1")
	public Integer sex;

	@Schema(description = "生日（yyyy-MM-dd；nullable）", example = "1990-01-01")
	public String birthday;

	@Schema(description = "地址", example = "")
	public String address;

	@Schema(description = "邮箱", example = "")
	public String email;

	@Schema(description = "行业", example = "")
	public String industry;

	@Schema(description = "收入", example = "")
	public String income;

	@Schema(description = "学历", example = "")
	public String edu_background;

	@Schema(description = "爱好（JSON 解析：对象→Map，数组→List，空/非法→{}；null 保留）", example = "[]")
	public Object habbit;

	@Schema(description = "头像 URL", example = "")
	public String avatar;

	@Schema(description = "微信 unionid（最早 wechat 关联；nullable）", example = "")
	public String unionid;

	@Schema(description = "微信 open_id（nullable）", example = "")
	public String open_id;

	@Schema(description = "微信昵称（仅 wechat_nickname 过滤时取值，否则恒 \"\"）", example = "")
	public String nickname;

	@Schema(description = "付费会员标签（有效 rel 优先 svip，否则首个 vip_type；无有效 rel 时键不存在）", example = "svip")
	public String vip_grade;

	@Schema(description = "标签列表（本地标签 17 键行；CRM 开启时追加 CRM 动态键行 tag_id=\"crm\"；无标签 []）")
	public List<MembersMemberListTagItemDoc> tagList;

	@Schema(description = "是否社区团长（字符串 \"0\"/\"1\"，与 Open 及 shop 开关一致）", example = "0")
	public String is_chief;

	@Schema(description = "注册门店名称（reg_distributor>0 时解析，否则 \"\"）", example = "总店")
	public String reg_distributor_name;

	@Schema(description = "维护门店名称（op_distributor>0 时解析，否则 \"\"）", example = "")
	public String maintain_store;

	@Schema(description = "邀请人展示（手机号；无邀请人 \"-\"；datapass 阻断时脱敏）", example = "13800138000")
	public String inviter;

	@Schema(description = "配置请求字段值（**动态键**：member_info 模块 is_open 配置字段 key_name → 会员值；"
			+ "单选字段映射为选项文案；多选字段为 {name,ischecked} 行数组；无开启字段 → {}。"
			+ "证据：AdminMemberGetInfoConfigRequestFieldsPortImpl.applyOpenRowsToMemberRow:113-166）",
			example = "{\"mobile\":\"13800138000\",\"truename\":\"张三\"}")
	public Object requestFields;

	@Schema(description = "datapass 手机类字段键集（恒 1 键 mobile → 手机号类型配置字段 key_name 数组）")
	public MembersMemberInfoRowDoc.MembersMemberInfoDatapassFieldsDoc datapassRequestFields;

	@Schema(description = "营销中心绑定导购（**动态键对象**，透传 basics.member.getBindSalespersonBatch results[].salesperson_info；"
			+ "键由营销中心返回决定，常见键见 MembersMemberInfoSalesperson 16 键；未匹配/调用失败时键不存在。"
			+ "证据：AdminMemberGetMemberListService.applyBindSalespersonBatch:1028-1101）",
			example = "{\"salesperson_id\":1,\"employee_number\":\"E001\",\"store_bn\":\"S001\",\"store_name\":\"总店\"}")
	public Object salesperson_info;

	@Schema(description = "门店 ID（**仅 shop_id 过滤时输出**，SQL 追加列）", example = "1")
	public Long shop_id;

	@Schema(description = "门店名（**仅 shop_id 过滤时输出**，SQL 追加列）", example = "总店")
	public String store_name;

	@Schema(description = "是否可改上级（**仅 common.oem-shuyun=true**；boolean）", example = "false")
	public Boolean is_can_changepid;

	@Schema(description = "上级推广员信息（**仅 common.oem-shuyun=true**；无上级时首行补 {}，其余行键不存在）")
	public MembersMemberListPromoterInfoDoc promoter_info;

	/** tagList 本地标签元素（buildLegacyTagListRow:1216-1259，恒 17 键；meta 缺失时除 user_id/tag_id/company_id 外全 null）。 */
	@Schema(name = "MembersMemberListTagItem")
	public static class MembersMemberListTagItemDoc {

		@Schema(description = "会员 user_id", example = "1001")
		public Long user_id;

		@Schema(description = "标签 ID（本地标签 long；CRM 标签固定字符串 \"crm\"）", example = "1")
		public Object tag_id;

		@Schema(description = "公司 ID（rel 优先，meta 兜底；nullable）", example = "1")
		public Long company_id;

		@Schema(description = "标签名（meta 缺失 null）", example = "高价值")
		public String tag_name;

		@Schema(description = "描述", example = "")
		public String description;

		@Schema(description = "标签图标", example = "")
		public String tag_icon;

		@Schema(description = "添加人员 ID", example = "0")
		public Integer saleman_id;

		@Schema(description = "标签状态", example = "self")
		public String tag_status;

		@Schema(description = "分类 ID", example = "0")
		public Integer category_id;

		@Schema(description = "自有标签计数", example = "0")
		public Integer self_tag_count;

		@Schema(description = "标签颜色", example = "#ff1939")
		public String tag_color;

		@Schema(description = "字体颜色", example = "#ffffff")
		public String font_color;

		@Schema(description = "分销商 ID", example = "0")
		public Long distributor_id;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Long created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Long updated;

		@Schema(description = "标签来源", example = "self")
		public String source;

		@Schema(description = "企微标签 ID", example = "")
		public String wechat_tag_id;
	}

	/** promoter_info（resolvePromoterParentInfo:88-120，恒 5 键；仅 OEM 数云）。 */
	@Schema(name = "MembersMemberListPromoterInfo")
	public static class MembersMemberListPromoterInfoDoc {

		@Schema(description = "上级推广员 ID", example = "1")
		public Long promoter_id;

		@Schema(description = "上级推广员名（null → \"\"）", example = "推广员A")
		public String promoter_name;

		@Schema(description = "上级手机号（解密；无 → \"\"）", example = "13800138000")
		public String promoter_mobile;

		@Schema(description = "上级身份（恒 \"\"）", example = "")
		public String promoter_identity;

		@Schema(description = "是否下级（库内原值）", example = "1")
		public Integer is_subordinates;
	}
}