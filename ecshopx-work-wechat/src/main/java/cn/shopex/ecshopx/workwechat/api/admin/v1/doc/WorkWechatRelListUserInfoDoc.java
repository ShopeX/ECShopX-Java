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


package cn.shopex.ecshopx.workwechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导购企微关联行 user_info（members+members_info+关联反查，恒 45 键；无匹配 → []）。
 * 批量 members 按 user_id 倒序 LIMIT 100；mobile/username 解密明文；**password 列原样透出（代码原样，如实记录）**；nickname 恒空串；查询不过滤 company_id。
 */
@Schema(name = "WorkWechatRelListUserInfo")
public class WorkWechatRelListUserInfoDoc {

	@Schema(description = "会员 id", example = "1001")
	public Long user_id;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "等级 id", example = "1")
	public Object grade_id;

	@Schema(description = "手机号（解密明文）", example = "13800138000")
	public String mobile;

	@Schema(description = "会员卡号")
	public Object user_card_code;

	@Schema(description = "公众号 appid")
	public Object authorizer_appid;

	@Schema(description = "小程序 appid")
	public Object wxa_appid;

	@Schema(description = "来源 id")
	public Object source_id;

	@Schema(description = "监测 id")
	public Object monitor_id;

	@Schema(description = "最近来源 id")
	public Object latest_source_id;

	@Schema(description = "最近监测 id")
	public Object latest_monitor_id;

	@Schema(description = "注册时间", example = "1767225600")
	public Object created;

	@Schema(description = "更新时间")
	public Object updated;

	@Schema(description = "注册年", example = "2026")
	public Object created_year;

	@Schema(description = "注册月", example = "12")
	public Object created_month;

	@Schema(description = "注册日", example = "4")
	public Object created_day;

	@Schema(description = "线下卡号")
	public Object offline_card_code;

	@Schema(description = "邀请人 id")
	public Object inviter_id;

	@Schema(description = "来源渠道")
	public Object source_from;

	@Schema(description = "密码哈希（**DB 列原样透出，代码原样**）")
	public Object password;

	@Schema(description = "是否禁用", example = "false")
	public Object disabled;

	@Schema(description = "可用积分", example = "0")
	public Object use_point;

	@Schema(description = "备注")
	public Object remarks;

	@Schema(description = "第三方数据")
	public Object third_data;

	@Schema(description = "手机区号")
	public Object region_mobile;

	@Schema(description = "手机国家码")
	public Object mobile_country_code;

	@Schema(description = "注册店铺")
	public Object reg_distributor;

	@Schema(description = "注册导购")
	public Object reg_salesperson;

	@Schema(description = "首购导购")
	public Object fp_salesperson;

	@Schema(description = "是否首购", example = "false")
	public Object has_fp;

	@Schema(description = "运营店铺")
	public Object op_distributor;

	@Schema(description = "用户名（解密明文；无 info 行 → 空串）", example = "user1001")
	public String username;

	@Schema(description = "真实姓名（无 info → null）")
	public Object name;

	@Schema(description = "性别（无 info → 0）", example = "0")
	public Object sex;

	@Schema(description = "生日")
	public Object birthday;

	@Schema(description = "地址")
	public Object address;

	@Schema(description = "邮箱")
	public Object email;

	@Schema(description = "行业")
	public Object industry;

	@Schema(description = "收入")
	public Object income;

	@Schema(description = "学历")
	public Object edu_background;

	@Schema(description = "爱好（拼写原样 habbit）")
	public Object habbit;

	@Schema(description = "头像")
	public Object avatar;

	@Schema(description = "微信 unionid（关联表反查；无 → 空串）", example = "")
	public String unionid;

	@Schema(description = "微信 openid（无 → 空串）", example = "")
	public String open_id;

	@Schema(description = "昵称（恒空串，代码原样）", example = "")
	public String nickname;
}
