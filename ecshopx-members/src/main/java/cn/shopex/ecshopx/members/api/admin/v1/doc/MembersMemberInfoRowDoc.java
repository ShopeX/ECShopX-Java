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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；会员信息完整行（data 命中形态，62 顶层键）。
 * 证据：{@code AdminMemberGetMemberInfoService.getMemberInfo}（:90-131）：
 * 基础行 {@code MemberAccountService.mapMembersTable}（:1236-1268，29 键）+ {@code toMembersInfoApiMap(info,false)}（:1274-1304，20 键，重叠 4）；
 * 富化：{@code AdminMemberGetInfoConfigRequestFieldsPortImpl.enrichMemberInfoList}（requestFields/datapassRequestFields）、
 * {@code MemberDetailTagFieldsAssembler.assemble}（tagList/operation_tags/system_tags/tag_summary/tag_permissions/tag_data_status）、
 * {@code AdminMemberGetInfoKaquanPortImpl}（cardInfo/gradeInfo/vipgrade/coupon_num）、
 * applyWechatUserInfo（wechatUserInfo）、applyMarketingCenter（salesperson_info/store_info）、
 * applyRegDistributorName（reg_distributor 覆盖为名称字符串）、applyDeposit（deposit）、point、
 * applyDatapassMasking（x-datapass-block=1 时脱敏 mobile/username/birthday/address/sex）、
 * normalizeOtherParamsJsonStringsForThisEndpoint（other_params "[]"/"{}" → 结构化）。
 */
@Schema(name = "MembersMemberInfoRow")
public class MembersMemberInfoRowDoc {

	@Schema(description = "会员 user_id", example = "1")
	public Long user_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "会员卡等级 ID", example = "1")
	public Long grade_id;

	@Schema(description = "手机号（datapass 阻断时脱敏）", example = "13800138000")
	public String mobile;

	@Schema(description = "地区手机号", example = "")
	public String region_mobile;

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

	@Schema(description = "配置请求字段值（动态键：key_name → 会员值；单选字段映射为选项文案；无开启字段 → {}）",
			example = "{\"mobile\":\"13800138000\",\"truename\":\"张三\"}")
	public Object requestFields;

	@Schema(description = "datapass 手机类字段键集（恒 1 键 mobile → 手机号类型配置字段 key_name 数组）")
	public MembersMemberInfoDatapassFieldsDoc datapassRequestFields;

	@ArraySchema(schema = @Schema(implementation = MembersMemberInfoTagListItemDoc.class),
			arraySchema = @Schema(description = "混合标签列表（手动+系统，16 键；created DESC）"))
	public List<MembersMemberInfoTagListItemDoc> tagList;

	@ArraySchema(schema = @Schema(implementation = MembersMemberInfoOperationTagItemDoc.class),
			arraySchema = @Schema(description = "手动运营标签（4 键）"))
	public List<MembersMemberInfoOperationTagItemDoc> operation_tags;

	@ArraySchema(schema = @Schema(implementation = MembersMemberInfoSystemTagItemDoc.class),
			arraySchema = @Schema(description = "系统标签（8 键）"))
	public List<MembersMemberInfoSystemTagItemDoc> system_tags;

	@Schema(description = "标签统计（3 键）")
	public MembersMemberInfoTagSummaryDoc tag_summary;

	@Schema(description = "标签操作权限（4 键）")
	public MembersMemberInfoTagPermissionsDoc tag_permissions;

	@Schema(description = "标签数据状态（固定 ready）", example = "ready")
	public String tag_data_status;

	@Schema(description = "会员卡设置快照（9 键对象；未设置 → []）",
			oneOf = {MembersMemberInfoCardInfoDoc.class, MembersMemberInfoEmptyArrayDoc.class})
	public Object cardInfo;

	@Schema(description = "会员卡等级详情（14 键对象；grade_id 无效/查无 → null）",
			nullable = true, implementation = MembersMemberInfoGradeInfoDoc.class)
	public Object gradeInfo;

	@Schema(description = "付费会员等级（多形态对象；无等级 → {is_vip:false}；详见子 schema）")
	public MembersMemberInfoVipGradeDoc vipgrade;

	@Schema(description = "有效优惠券数（int，上限 int max）", example = "0")
	public Integer coupon_num;

	@Schema(description = "微信用户信息（12 键对象，user_id 为字符串；无关联/查无 → []）",
			oneOf = {MembersMemberInfoWechatUserDoc.class, MembersMemberInfoEmptyArrayDoc.class})
	public Object wechatUserInfo;

	@Schema(description = "营销中心绑定导购（16 归一化键对象，透传营销中心返回；unionid  unset/调用失败 → []）",
			oneOf = {MembersMemberInfoSalespersonDoc.class, MembersMemberInfoEmptyArrayDoc.class})
	public Object salesperson_info;

	@Schema(description = "绑定门店信息（恒 2 键 store_bn/store_name；无绑定 → 空串）")
	public MembersMemberInfoStoreInfoDoc store_info;

	@Schema(description = "储值余额（分，int；<0→0，>int max→int max）", example = "0")
	public Integer deposit;

	@Schema(description = "积分（long；读失败 → 0）", example = "0")
	public Long point;

	/** datapassRequestFields：恒 1 键 mobile。 */
	@Schema(name = "MembersMemberInfoDatapassFields")
	public static class MembersMemberInfoDatapassFieldsDoc {
		@Schema(description = "手机号类型配置字段 key_name 数组（无则 []）")
		public List<String> mobile;
	}

	/** tagList 元素（toMixedTagListItem:69-91，16 键）。 */
	@Schema(name = "MembersMemberInfoTagListItem")
	public static class MembersMemberInfoTagListItemDoc {
		@Schema(description = "标签 ID", example = "1")
		public Long tag_id;
		@Schema(description = "公司 ID", example = "1")
		public Long company_id;
		@Schema(description = "标签名", example = "高价值")
		public String tag_name;
		@Schema(description = "描述", example = "")
		public String description;
		@Schema(description = "标签图标", example = "")
		public String tag_icon;
		@Schema(description = "导购 ID", example = "0")
		public Long saleman_id;
		@Schema(description = "标签状态", example = "1")
		public Integer tag_status;
		@Schema(description = "分类 ID", example = "0")
		public Long category_id;
		@Schema(description = "自有标签计数", example = "0")
		public Integer self_tag_count;
		@Schema(description = "标签颜色", example = "")
		public String tag_color;
		@Schema(description = "字体颜色", example = "")
		public String font_color;
		@Schema(description = "门店 ID", example = "0")
		public Long distributor_id;
		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Long created;
		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Long updated;
		@Schema(description = "类型（system 系统 / manual 手动）", example = "manual")
		public String type;
		@Schema(description = "标签编码", example = "")
		public String code;
	}

	/** operation_tags 元素（toOperationTagItem:94-100，4 键）。 */
	@Schema(name = "MembersMemberInfoOperationTagItem")
	public static class MembersMemberInfoOperationTagItemDoc {
		@Schema(description = "标签 ID", example = "1")
		public Long id;
		@Schema(description = "标签名", example = "高价值")
		public String name;
		@Schema(description = "类型（固定 manual）", example = "manual")
		public String type;
		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Long updated_at;
	}

	/** system_tags 元素（toSystemTagItem:103-117，8 键）。 */
	@Schema(name = "MembersMemberInfoSystemTagItem")
	public static class MembersMemberInfoSystemTagItemDoc {
		@Schema(description = "标签 ID", example = "1")
		public Long id;
		@Schema(description = "系统标签编码", example = "new_member")
		public String code;
		@Schema(description = "标签名", example = "新会员")
		public String name;
		@Schema(description = "类型（固定 system）", example = "system")
		public String type;
		@Schema(description = "描述", example = "")
		public String description;
		@Schema(description = "规则版本（缺省 1）", example = "1")
		public Integer rule_version;
		@Schema(description = "生效时间（Unix 秒；rel 缺失 → 0）", example = "0")
		public Long effective_at;
		@Schema(description = "更新时间（Unix 秒；优先 rel.updated_at）", example = "1700000000")
		public Long updated_at;
	}

	/** tag_summary（3 键）。 */
	@Schema(name = "MembersMemberInfoTagSummary")
	public static class MembersMemberInfoTagSummaryDoc {
		@Schema(description = "手动标签数", example = "1")
		public Integer operation_count;
		@Schema(description = "系统标签数", example = "0")
		public Integer system_count;
		@Schema(description = "快照时间（Unix 秒）", example = "1700000000")
		public Long snapshot_at;
	}

	/** tag_permissions（4 键，固定值）。 */
	@Schema(name = "MembersMemberInfoTagPermissions")
	public static class MembersMemberInfoTagPermissionsDoc {
		@Schema(description = "可查看（固定 true）", example = "true")
		public Boolean can_view;
		@Schema(description = "可加手动标签（固定 true）", example = "true")
		public Boolean can_add_operation;
		@Schema(description = "可移手动标签（固定 true）", example = "true")
		public Boolean can_remove_operation;
		@Schema(description = "可编辑系统标签（固定 false）", example = "false")
		public Boolean can_edit_system;
	}

	/** cardInfo（MemberCardSetService.toResponseMap:138-149，9 键）。 */
	@Schema(name = "MembersMemberInfoCardInfo")
	public static class MembersMemberInfoCardInfoDoc {
		@Schema(description = "公司 ID", example = "1")
		public Long company_id;
		@Schema(description = "商户名称", example = "示例商户")
		public String brand_name;
		@Schema(description = "商户 logo URL", example = "")
		public String logo_url;
		@Schema(description = "会员卡名称", example = "示例会员卡")
		public String title;
		@Schema(description = "背景颜色", example = "#FFFFFF")
		public String color;
		@Schema(description = "code 类型", example = "1")
		public String code_type;
		@Schema(description = "自定义背景图", example = "")
		public String background_pic_url;
		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;
		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer updated;
	}

	/** gradeInfo（MemberCardGradeSingleRowQueryService.buildBaseRow:61-77，14 键；多语言覆盖）。 */
	@Schema(name = "MembersMemberInfoGradeInfo")
	public static class MembersMemberInfoGradeInfoDoc {
		@Schema(description = "公司 ID（字符串）", example = "1")
		public String company_id;
		@Schema(description = "等级 ID", example = "1")
		public Long grade_id;
		@Schema(description = "等级名（多语言切片）", example = "普通会员")
		public String grade_name;
		@Schema(description = "是否默认等级（boolean）", example = "true")
		public Boolean default_grade;
		@Schema(description = "背景图 URL", example = "")
		public String background_pic_url;
		@Schema(description = "等级背景", example = "")
		public String grade_background;
		@Schema(description = "升级条件（JSON 解码；空/非法 → []）")
		public Object promotion_condition;
		@Schema(description = "权益（JSON 解码；空/非法 → {}）")
		public Object privileges;
		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;
		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer updated;
		@Schema(description = "第三方数据", example = "")
		public String third_data;
		@Schema(description = "外部 ID", example = "")
		public String external_id;
		@Schema(description = "描述（多语言切片）", example = "")
		public String description;
		@Schema(description = "DM 等级编码", example = "")
		public String dm_grade_code;
	}

	/** vipgrade（VipGradeUserVipGradeGetService.userVipGradeGet；多形态，键随分支出现）。 */
	@Schema(name = "MembersMemberInfoVipGrade",
			description = "付费会员等级：无等级 {is_vip:false}；有配置无 rel 含 is_open/is_had_vip/discount+等级配置键；有 rel 含有效期键")
	public static class MembersMemberInfoVipGradeDoc {
		@Schema(description = "是否 VIP（boolean；恒存在）", example = "false")
		public Boolean is_vip;
		@Schema(description = "付费会员是否开启（boolean）", example = "false")
		public Boolean is_open;
		@Schema(description = "是否曾持有 VIP（boolean）", example = "false")
		public Boolean is_had_vip;
		@Schema(description = "付费等级 ID（缺省 0）", example = "1")
		public Long vip_grade_id;
		@Schema(description = "VIP 类型（vip/svip）", example = "svip")
		public String vip_type;
		@Schema(description = "等级类型（vip/svip）", example = "svip")
		public String lv_type;
		@Schema(description = "到期时间（Unix 秒）", example = "1800000000")
		public Long end_date;
		@Schema(description = "到期日期（yyyy-MM-dd，系统时区）", example = "2027-01-01")
		public String end_time;
		@Schema(description = "剩余天数（向上取整；过期 0）", example = "30")
		public Long day;
		@Schema(description = "是否有效（day>0）", example = "true")
		public Boolean valid;
		@Schema(description = "折扣（privileges.discount；缺省 0）", example = "95")
		public Integer discount;
		@Schema(description = "等级名", example = "进阶会员")
		public String grade_name;
		@Schema(description = "引导标题", example = "")
		public String guide_title;
		@Schema(description = "背景图 URL", example = "")
		public String background_pic_url;
	}

	/** wechatUserInfo（wechatUserToMap:2676-2689 + user_id 字符串，12 键）。 */
	@Schema(name = "MembersMemberInfoWechatUser")
	public static class MembersMemberInfoWechatUserDoc {
		@Schema(description = "公司 ID", example = "1")
		public Long company_id;
		@Schema(description = "公众号 appid", example = "")
		public String authorizer_appid;
		@Schema(description = "openid", example = "")
		public String open_id;
		@Schema(description = "unionid", example = "")
		public String unionid;
		@Schema(description = "微信昵称", example = "")
		public String nickname;
		@Schema(description = "微信头像", example = "")
		public String headimgurl;
		@Schema(description = "邀请人 ID", example = "0")
		public Long inviter_id;
		@Schema(description = "来源", example = "")
		public String source_from;
		@Schema(description = "是否需迁移", example = "false")
		public Boolean need_transfer;
		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Long created;
		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Long updated;
		@Schema(description = "会员 user_id（**字符串**）", example = "1")
		public String user_id;
	}

	/** salesperson_info（applyMarketingCenter 透传营销中心 + normalizeSalespersonBranchC:266-283 归一化 16 键）。 */
	@Schema(name = "MembersMemberInfoSalesperson",
			description = "营销中心绑定导购（透传返回键；下列 16 键存在时归一化类型）")
	public static class MembersMemberInfoSalespersonDoc {
		@Schema(description = "导购 ID（long）", example = "1")
		public Long salesperson_id;
		@Schema(description = "企微 userid（string）", example = "")
		public String work_userid;
		@Schema(description = "成员 ID（string）", example = "")
		public String member_id;
		@Schema(description = "外部成员类型（int）", example = "1")
		public Integer external_member_type;
		@Schema(description = "外部 userid（string）", example = "")
		public String external_userid;
		@Schema(description = "套件外部 userid（string）", example = "")
		public String suite_external_userid;
		@Schema(description = "unionid（string）", example = "")
		public String unionid;
		@Schema(description = "成员状态（int）", example = "1")
		public Integer member_status;
		@Schema(description = "绑定状态（int）", example = "1")
		public Integer bind_status;
		@Schema(description = "绑定时间（long）", example = "1700000000")
		public Long bind_time;
		@Schema(description = "解绑时间（long）", example = "0")
		public Long bind_cancel_time;
		@Schema(description = "好友状态（int）", example = "1")
		public Integer friend_status;
		@Schema(description = "成为好友时间（long）", example = "1700000000")
		public Long become_friend_time;
		@Schema(description = "工号（string）", example = "")
		public String employee_number;
		@Schema(description = "门店编码（string）", example = "")
		public String store_bn;
		@Schema(description = "门店名（string）", example = "")
		public String store_name;
	}

	/** store_info（恒 2 键）。 */
	@Schema(name = "MembersMemberInfoStoreInfo")
	public static class MembersMemberInfoStoreInfoDoc {
		@Schema(description = "门店编码（无绑定空串）", example = "")
		public String store_bn;
		@Schema(description = "门店名（无绑定空串）", example = "")
		public String store_name;
	}
}