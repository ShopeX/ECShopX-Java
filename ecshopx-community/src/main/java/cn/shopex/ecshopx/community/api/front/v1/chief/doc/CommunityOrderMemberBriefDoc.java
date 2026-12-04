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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；订单行 member（MemberAccountService.getMemberInfo：members 29 键 + members_info 20 键〔重叠 4〕+ requestFields/datapassRequestFields 恒 [] = 47 键；无会员 → {}）。
 */
@Schema(name = "CommunityOrderMemberBrief")
public class CommunityOrderMemberBriefDoc {

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object user_id;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object company_id;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object grade_id;

	@Schema(description = "手机号（**DB 密文原样**）", nullable = true)
	public Object mobile;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object region_mobile;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object mobile_country_code;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object user_card_code;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object offline_card_code;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object inviter_id;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object source_from;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object source_id;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object monitor_id;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object latest_source_id;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object latest_monitor_id;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object authorizer_appid;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object use_point;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object wxa_appid;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object alipay_appid;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object created;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object updated;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object disabled;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object remarks;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object third_data;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object reg_distributor;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object reg_salesperson;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object fp_salesperson;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object has_fp;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object is_become_friend;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object op_distributor;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object username;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object name;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object avatar;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object sex;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object birthday;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object address;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object email;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object industry;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object income;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object edu_background;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object habbit;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object have_consume;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object other_params;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object isGetWxInfo;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object dm_member_id;

	@Schema(description = "members/members_info 表列原值（可 null）", nullable = true)
	public Object dm_card_no;

	@Schema(description = "恒 []（本路径不富化）", nullable = true)
	public Object requestFields;

	@Schema(description = "恒 []（本路径不富化）", nullable = true)
	public Object datapassRequestFields;
}
