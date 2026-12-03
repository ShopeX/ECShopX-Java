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


package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；管理端推广员列表行（PromoterAdminListOrchestratorService.getPromoterList）。
 * 键来源分层：popularize_promoter p.*（25，snake_case）+ formatPromoterData 8 + nameSalePerson
 * + members.* 宽合并（33，含 members_info.sex；name/avatar/habbit 已移除；promoter 同名列覆盖）
 * + total_count>0 时统计 11 + shopdata 4 + 条件 identity_name（OEM）= **上限 83 键**。
 * JDBC map 对 null 列省略键（MP 3.5.16 无 ObjectWrapperFactory），completer 对稳定列补 null/默认值；
 * created_year/month/day 为字符串；updated 为十进制秒字符串（仅 promoter 行）。
 * DataPass 真值：mobile/pmobile maskMobile、username maskTruename（nickname 本端点不掩码）。
 */
@Schema(name = "PopularizePromoterListRow")
public class PopularizePromoterListRowDoc {

	@Schema(description = "推广员 ID（popularize_promoter.id）", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "会员用户 ID", example = "2")
	public Long user_id;

	@Schema(description = "推广员身份 ID（JDBC null 时 completer 填 0）", example = "0")
	public Long identity_id;

	@Schema(description = "是否可发展下级（null 时填 0）", example = "0")
	public Integer is_subordinates;

	@Schema(description = "上级推广员 ID（JDBC null 时 completer 填 0）", example = "1")
	public Long pid;

	@Schema(description = "上级手机号（null → 空串；DataPass 真值且非空白 → maskMobile）", example = "")
	public String pmobile;

	@Schema(description = "上级推广员名称（null → 空串）", example = "")
	public String pname;

	@Schema(description = "自定义店铺名称（null → 空串）", example = "")
	public String shop_name;

	@Schema(description = "提现支付宝姓名（null → 空串）", example = "")
	public String alipay_name;

	@Schema(description = "推广店铺描述（null → 空串）", example = "")
	public String brief;

	@Schema(description = "推广店铺封面（null → 空串）", example = "")
	public String shop_pic;

	@Schema(description = "提现支付宝账号（null → 空串）", example = "")
	public String alipay_account;

	@Schema(description = "推广员等级（null 时填 0）", example = "1")
	public Integer grade_level;

	@Schema(description = "是否推广员（过滤恒 1）", example = "1")
	public Integer is_promoter;

	@Schema(description = "开店状态 0 未开店 1 已开店 2 申请中 3 禁用 4 审核拒绝（null 时填 0）", example = "0")
	public Integer shop_status;

	@Schema(description = "审核拒绝原因（null → 空串）", example = "")
	public String reason;

	@Schema(description = "是否禁用（null 时填 0）", example = "0")
	public Integer disabled;

	@Schema(description = "是否有购买记录（null 时填 0）", example = "0")
	public Integer is_buy;

	@Schema(description = "推广员名称（null → 空串）", example = "")
	public String promoter_name;

	@Schema(description = "地区 ID（null → 空串）", example = "")
	public String regions_id;

	@Schema(description = "地址（null → 空串）", example = "")
	public String address;

	@Schema(description = "推广员创建时间（Unix 秒；members 同名列被 promoter 覆盖）", example = "1700000000")
	public Integer created;

	@Schema(description = "推广员更新时间（**十进制秒字符串**，仅取 promoter JDBC 行，毫秒自动除 1000；缺失/不可解析 → null）", example = "\"1700000000\"")
	public String updated;

	@Schema(description = "推广员 ID（=id，无该键时补齐）", example = "1")
	public Long promoter_id;

	@Schema(description = "直属下级数（countDirectChildrenByPidList，查无 0）", example = "0")
	public Long children_count;

	@Schema(description = "绑定日期（yyyy-MM-dd Asia/Shanghai；created null → 空串）", example = "\"2023-11-15\"")
	public String bind_date;

	@Schema(description = "会员手机号（摘要查无/uid≤0 → 空串；DataPass 真值且非空白 → maskMobile：前3+******+第10位起）", example = "\"13800138000\"")
	public String mobile;

	@Schema(description = "会员用户名（查无空串；DataPass 真值 → maskTruename 末位保留）", example = "\"user2\"")
	public String username;

	@Schema(description = "微信昵称（查无空串；本端点不掩码）", example = "")
	public String nickname;

	@Schema(description = "微信头像（查无空串）", example = "")
	public String headimgurl;

	@Schema(description = "等级显示名（readPromoterGradeDisplayName，custom_name 优先）", example = "\"一级推广员\"")
	public String promoter_grade_name;

	@Schema(description = "等级开关（**字符串 true/false**）", example = "\"false\"")
	public String is_open_promoter_grade;

	@Schema(description = "业务员名（mapUserIdToSalespersonName，查无空串；恒在）", example = "")
	public String nameSalePerson;

	@Schema(description = "会员等级 ID（members）", example = "1")
	public Long grade_id;

	@Schema(description = "带区号手机号（members）", example = "")
	public String region_mobile;

	@Schema(description = "手机号区号（members）", example = "")
	public String mobile_country_code;

	@Schema(description = "登录邮箱（members，可 null 缺席）", example = "")
	public String login_email;

	@Schema(description = "邮箱激活时间 Unix 秒（members，NULL=未激活，可缺席）", example = "1700000000")
	public Long email_verified_at;

	@Schema(description = "会员密码哈希（members.* 原样透出）", example = "\"$2y$10$example\"")
	public String password;

	@Schema(description = "会员卡号（members）", example = "")
	public String user_card_code;

	@Schema(description = "线下会员卡号（members；缺失时补 null）", example = "null")
	public String offline_card_code;

	@Schema(description = "公众号 appid（members；缺失时补 null）", example = "null")
	public String authorizer_appid;

	@Schema(description = "小程序 appid（members，可 null 缺席）", example = "null")
	public String wxa_appid;

	@Schema(description = "支付宝小程序 appid（members，可 null 缺席）", example = "null")
	public String alipay_appid;

	@Schema(description = "推荐人 ID（members）", example = "0")
	public Long inviter_id;

	@Schema(description = "来源类型（members，缺省 default）", example = "\"default\"")
	public String source_from;

	@Schema(description = "来源 ID（members，可 null 缺席）", example = "null")
	public Long source_id;

	@Schema(description = "监控页面 ID（members，可 null 缺席）", example = "null")
	public Long monitor_id;

	@Schema(description = "最近来源 ID（members，可 null 缺席）", example = "null")
	public Long latest_source_id;

	@Schema(description = "最近监控页面 ID（members，可 null 缺席）", example = "null")
	public Long latest_monitor_id;

	@Schema(description = "会员备注（members；缺失时补 null）", example = "null")
	public String remarks;

	@Schema(description = "会员注册日期时间（yyyy-MM-dd HH:mm:ss Shanghai；created≤0 → 空串）", example = "\"2023-11-15 06:13:20\"")
	public String created_date;

	@Schema(description = "注册年（**字符串**；DB 值>0 优先，否则按 created 换算，无 → 字符串 0）", example = "\"2023\"")
	public String created_year;

	@Schema(description = "注册月（字符串，规则同 created_year）", example = "\"11\"")
	public String created_month;

	@Schema(description = "注册日（字符串，规则同 created_year）", example = "\"15\"")
	public String created_day;

	@Schema(description = "是否可用积分（members boolean）", example = "false")
	public Boolean use_point;

	@Schema(description = "第三方数据（members；缺失时补 null）", example = "null")
	public String third_data;

	@Schema(description = "注册时分销商 ID（members）", example = "0")
	public Integer reg_distributor;

	@Schema(description = "注册时导购 ID（members，可 null 缺席）", example = "null")
	public String reg_salesperson;

	@Schema(description = "分配的店铺 ID（members）", example = "0")
	public Integer op_distributor;

	@Schema(description = "分配导购员工编号（members；缺失时补 null）", example = "null")
	public String fp_salesperson;

	@Schema(description = "是否有分配导购（members boolean）", example = "false")
	public Boolean has_fp;

	@Schema(description = "是否已加为好友（members boolean）", example = "false")
	public Boolean is_become_friend;

	@Schema(description = "数云线上 wxapp 同步成功时间（members，可 null 缺席）", example = "null")
	public Integer shuyun_open_online_wxapp_sync_at;

	@Schema(description = "店务注册分销商 ID（members，可 null 缺席）", example = "null")
	public Integer offline_reg_distributor;

	@Schema(description = "性别（members_info 联查：0 未知 1 男 2 女，可 null 缺席）", example = "0")
	public Integer sex;

	@Schema(description = "【total>0】订单商品总额（分；统计缺省 0）", example = "0")
	public Long itemTotalPrice;

	@Schema(description = "【total>0】佣金总额（分）", example = "0")
	public Long rebateTotal;

	@Schema(description = "【total>0】未结算佣金（分）", example = "0")
	public Long noCloseRebate;

	@Schema(description = "【total>0】已提现佣金（分）", example = "0")
	public Long cashWithdrawalRebate;

	@Schema(description = "【total>0】提现冻结佣金（分）", example = "0")
	public Long freezeCashWithdrawalRebate;

	@Schema(description = "【total>0】充值返利佣金（分）", example = "0")
	public Long rechargeRebate;

	@Schema(description = "【total>0】已支付佣金（分）", example = "0")
	public Long payedRebate;

	@Schema(description = "【total>0】充值积分", example = "0")
	public Long rechargePoint;

	@Schema(description = "【total>0】已提现积分", example = "0")
	public Long cashWithdrawalPoint;

	@Schema(description = "【total>0】未结算积分", example = "0")
	public Long noClosePoint;

	@Schema(description = "【total>0】积分总额", example = "0")
	public Long pointTotal;

	@Schema(description = "【total>0】店铺维度佣金合计（当前实现恒 0）", example = "0")
	public Long shopdata_price_sum;

	@Schema(description = "【total>0】店铺维度返利合计（恒 0）", example = "0")
	public Long shopdata_rebate_sum;

	@Schema(description = "【total>0】店铺维度未结算返利合计（恒 0）", example = "0")
	public Long shopdata_rebate_sum_noclose;

	@Schema(description = "【total>0】店铺维度订单总额（恒 0）", example = "0")
	public Long shopdata_total_fee;

	@Schema(description = "【条件键：OEM 数云且 identity_id>0 且查有】推广员身份名", example = "")
	public String identity_name;

}
