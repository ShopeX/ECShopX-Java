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


package cn.shopex.ecshopx.wsugc.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；评论详情 userInfo（members 29 键 + members_info 18 键（user_id/company_id/created/updated 覆盖）+ requestFields/datapassRequestFields 恒空数组 + nickanme/headimgurl）。
 * **无 members 行 → 仅 nickanme/headimgurl/两占位数组 4 键**；mobile/username 为 DB 加密值原样（此路径未解密，代码原样）；nickanme 拼写原样。
 */
@Schema(name = "WsugcCommentDetailUserInfo")
public class WsugcCommentDetailUserInfoDoc {

	@Schema(description = "会员 id", example = "1001")
	public Object user_id;

	@Schema(description = "公司 id", example = "1")
	public Object company_id;

	@Schema(description = "等级 id", example = "1")
	public Object grade_id;

	@Schema(description = "手机号（**DB 加密值原样，未解密**）", example = "enc-mobile")
	public Object mobile;

	@Schema(description = "手机区号")
	public Object region_mobile;

	@Schema(description = "手机国家码")
	public Object mobile_country_code;

	@Schema(description = "会员卡号")
	public Object user_card_code;

	@Schema(description = "线下卡号")
	public Object offline_card_code;

	@Schema(description = "邀请人 id（null→0）", example = "0")
	public Object inviter_id;

	@Schema(description = "来源渠道（null→default）", example = "default")
	public Object source_from;

	@Schema(description = "来源 id")
	public Object source_id;

	@Schema(description = "监测 id")
	public Object monitor_id;

	@Schema(description = "最近来源 id")
	public Object latest_source_id;

	@Schema(description = "最近监测 id")
	public Object latest_monitor_id;

	@Schema(description = "公众号 appid")
	public Object authorizer_appid;

	@Schema(description = "可用积分（Boolean 化）", example = "false")
	public Object use_point;

	@Schema(description = "小程序 appid")
	public Object wxa_appid;

	@Schema(description = "支付宝 appid")
	public Object alipay_appid;

	@Schema(description = "注册时间秒（info 行覆盖）", example = "1767225600")
	public Object created;

	@Schema(description = "更新时间秒（info 行覆盖）", example = "1767225600")
	public Object updated;

	@Schema(description = "是否禁用（Boolean 化）", example = "false")
	public Object disabled;

	@Schema(description = "备注")
	public Object remarks;

	@Schema(description = "第三方数据")
	public Object third_data;

	@Schema(description = "注册店铺（null→0）", example = "0")
	public Object reg_distributor;

	@Schema(description = "注册导购")
	public Object reg_salesperson;

	@Schema(description = "首购导购")
	public Object fp_salesperson;

	@Schema(description = "是否首购（Boolean 化）", example = "false")
	public Object has_fp;

	@Schema(description = "是否已成为好友（Boolean 化）", example = "false")
	public Object is_become_friend;

	@Schema(description = "运营店铺（null→0）", example = "0")
	public Object op_distributor;

	@Schema(description = "用户名（**DB 加密值原样**）", example = "enc-username")
	public Object username;

	@Schema(description = "真实姓名")
	public Object name;

	@Schema(description = "头像")
	public Object avatar;

	@Schema(description = "性别（null→0）", example = "0")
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

	@Schema(description = "爱好（解析为列表）", example = "[]")
	public Object habbit;

	@Schema(description = "是否消费过（Boolean 化）", example = "false")
	public Object have_consume;

	@Schema(description = "扩展参数（JSON 字符串形态）", example = "[]")
	public Object other_params;

	@Schema(description = "是否已取微信信息（other_params 推导）", example = "false")
	public Object isGetWxInfo;

	@Schema(description = "第三方会员 id")
	public Object dm_member_id;

	@Schema(description = "第三方卡号")
	public Object dm_card_no;

	@Schema(description = "请求字段占位（恒空数组）", example = "[]")
	public java.util.List<Object> requestFields;

	@Schema(description = "脱敏请求字段占位（恒空数组）", example = "[]")
	public java.util.List<Object> datapassRequestFields;

	@Schema(description = "昵称（**拼写原样 nickanme**；微信昵称 trim，无 → 空串；覆盖 member 同名无此键）", example = "用户A")
	public String nickanme;

	@Schema(description = "微信头像（无 → 空串）", example = "")
	public String headimgurl;
}
