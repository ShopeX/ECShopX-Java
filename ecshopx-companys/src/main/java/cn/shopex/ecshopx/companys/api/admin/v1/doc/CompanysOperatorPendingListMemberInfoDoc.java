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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；挂单列表行 memberInfo（条件键：user_id&gt;0 且会员存在时出现），对应
 * {@code OperatorPendingListMemberLookupService.listPendingDataMemberRows}。
 * 16 键恒有（Java 归一/空串/null 填充）；其余键来自 members/members_info SQL，
 * MyBatis 默认 callSettersOnNulls=false → NULL 列整体缺键（条件键）。
 * mobile/username 经 SensitiveFieldEncryptor.decrypt（禁用/异常时原样返回）。
 */
@Schema(name = "CompanysOperatorPendingListMemberInfo", description = "挂单归属会员摘要（条件键）")
public class CompanysOperatorPendingListMemberInfoDoc {

	// ── 恒有 16 键 ──
	@Schema(description = "会员 ID（>0）", example = "5")
	public Long user_id;

	@Schema(description = "手机号（解密；缺省空串）", example = "13800000000")
	public String mobile;

	@Schema(description = "姓名（members_info.username 解密；缺省空串）")
	public String username;

	@Schema(description = "昵称，恒空串", example = "")
	public String nickname;

	@Schema(description = "名称（null 填充）")
	public String name;

	@Schema(description = "线下卡号（null 填充）")
	public String offline_card_code;

	@Schema(description = "备注（null 填充）")
	public String remarks;

	@Schema(description = "第三方数据（null 填充）")
	public String third_data;

	@Schema(description = "生日（null 填充）")
	public String birthday;

	@Schema(description = "地址（null 填充）")
	public String address;

	@Schema(description = "行业（null 填充）")
	public String industry;

	@Schema(description = "收入（null 填充）")
	public String income;

	@Schema(description = "教育背景（null 填充）")
	public String edu_background;

	@Schema(description = "固定导购（null 填充）")
	public String fp_salesperson;

	@Schema(description = "微信 unionid（无关联归空串）")
	public String unionid;

	@Schema(description = "微信 open_id（按 unionid 解析；缺省空串）")
	public String open_id;

	// ── 条件键（SQL 非 NULL 才出现） ──
	@Schema(description = "租户 ID（条件键）")
	public Long company_id;

	@Schema(description = "等级 ID（条件键）")
	public Long grade_id;

	@Schema(description = "会员卡号（条件键）")
	public String user_card_code;

	@Schema(description = "授权方 appid（条件键）")
	public String authorizer_appid;

	@Schema(description = "小程序 appid（条件键）")
	public String wxa_appid;

	@Schema(description = "来源 ID（条件键）")
	public Long source_id;

	@Schema(description = "监控 ID（条件键）")
	public Long monitor_id;

	@Schema(description = "最新来源 ID（条件键）")
	public Long latest_source_id;

	@Schema(description = "最新监控 ID（条件键）")
	public Long latest_monitor_id;

	@Schema(description = "创建时间（条件键）")
	public Long created;

	@Schema(description = "更新时间（条件键）")
	public Long updated;

	@Schema(description = "创建年（条件键）")
	public Integer created_year;

	@Schema(description = "创建月（条件键）")
	public Integer created_month;

	@Schema(description = "创建日（条件键）")
	public Integer created_day;

	@Schema(description = "邀请人 ID（条件键）")
	public Long inviter_id;

	@Schema(description = "来源（条件键）")
	public String source_from;

	@Schema(description = "密码哈希（条件键；非 NULL 时透出）")
	public String password;

	@Schema(description = "是否禁用（条件键）")
	public Boolean disabled;

	@Schema(description = "是否使用积分（条件键）")
	public Boolean use_point;

	@Schema(description = "区域手机号（条件键）")
	public String region_mobile;

	@Schema(description = "手机国家码（条件键）")
	public String mobile_country_code;

	@Schema(description = "注册店铺（条件键）")
	public Integer reg_distributor;

	@Schema(description = "注册导购（条件键）")
	public String reg_salesperson;

	@Schema(description = "是否有固定导购（条件键）")
	public Boolean has_fp;

	@Schema(description = "操作店铺（条件键）")
	public Integer op_distributor;

	@Schema(description = "性别（members_info，条件键）")
	public Integer sex;

	@Schema(description = "邮箱（members_info，条件键）")
	public String email;

	@Schema(description = "爱好（members_info JSON 数组字符串，条件键）")
	public String habbit;

	@Schema(description = "头像（members_info，条件键）")
	public String avatar;
}